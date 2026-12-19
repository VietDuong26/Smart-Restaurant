package com.example.SmartRestaurant.service.prediction;

import com.example.SmartRestaurant.common.enums.HistoryDataType;
import com.example.SmartRestaurant.common.enums.IngredientStatus;
import com.example.SmartRestaurant.dto.projection.IngredientPredictionDTO;
import com.example.SmartRestaurant.dto.projection.IngredientTrainingDatasetDTO;
import com.example.SmartRestaurant.dto.projection.ModelMetrics;
import com.example.SmartRestaurant.dto.request.IngredientPredictRequest;
import com.example.SmartRestaurant.dto.response.IngredientPredictResponse;
import com.example.SmartRestaurant.entity.IngredientEntity;
import com.example.SmartRestaurant.entity.ShopEntity;
import com.example.SmartRestaurant.exception.NotFoundException;
import com.example.SmartRestaurant.exception.ValidateException;
import com.example.SmartRestaurant.mapper.IngredientMapper;
import com.example.SmartRestaurant.repository.IngredientRepository;
import com.example.SmartRestaurant.repository.ShopRepository;
import com.example.SmartRestaurant.repository.dashboard.DashBoardRepository;
import com.example.SmartRestaurant.service.authorization.AuthorizationService;
import jakarta.transaction.Transactional;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import ml.dmlc.xgboost4j.java.Booster;
import ml.dmlc.xgboost4j.java.DMatrix;
import ml.dmlc.xgboost4j.java.XGBoost;
import ml.dmlc.xgboost4j.java.XGBoostError;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
@Transactional
public class PredictionServiceImplement implements PredictionService {
    DashBoardRepository repository;
    ShopRepository shopRepository;
    AuthorizationService authorizationService;
    IngredientRepository ingredientRepository;
    IngredientMapper ingredientMapper;

    @Override
    public List<IngredientPredictResponse> predict(IngredientPredictRequest request, Long shopId) {
        try {
            List<IngredientPredictResponse> predictedIngredients = new ArrayList<>();
            ShopEntity shop = shopRepository.findById(shopId)
                    .orElseThrow(() -> new NotFoundException("Cửa hàng"));
            authorizationService.checkOwnerOrPermissionInShop(shop, "PERM_TOTAL_CONSUMPTION_PREDICT");
            Set<IngredientEntity> ingredients =
                    ingredientRepository.findAllByIdInAndShopIdAndStatus(request.getIngredientIds(),
                            shopId,
                            IngredientStatus.ACTIVE);

            if (ingredients.size() != request.getIngredientIds().size()) {
                throw new ValidateException("Có nguyên liệu không hợp lệ");
            }
            Map<Long, IngredientEntity> ingredientMap = new HashMap<>();
            for (IngredientEntity i : ingredients) {
                ingredientMap.put(
                        i.getId(),
                        i
                );
            }
            LocalDate end = LocalDate.now();
            LocalDate start = switch (request.getType()) {
                case WEEK -> end.minusDays(6);
                case MONTH -> end.minusDays(29);
                case YEAR -> end.minusDays(364);
            };
            int totalDays = (int) ChronoUnit.DAYS.between(start, end) + 1;

            int trainDays = (int) Math.floor(totalDays * 0.8);
            for (Long ingredientId : request.getIngredientIds()) {
                List<IngredientTrainingDatasetDTO> trainingDataset = repository.getTrainingDataset(
                        shopId,
                        start,
                        start.plusDays(trainDays - 1),
                        ingredientId);
                List<IngredientTrainingDatasetDTO> testingDataset = repository.getTrainingDataset(
                        shopId,
                        start.plusDays(trainDays),
                        end,
                        ingredientId);
                DMatrix trainingMatrix = createDMatrix(trainingDataset);
                DMatrix testingMatrix = createDMatrix(testingDataset);
                Booster model = trainModel(trainingMatrix,request.getType());
                float[][] predictions = model.predict(testingMatrix);
                float[] predicted = new float[predictions.length];
                for (int i = 0; i < predictions.length; i++) {
                    predicted[i] = predictions[i][0];
                }
                float[] actual = new float[testingDataset.size()];
                for (int i = 0; i < testingDataset.size(); i++) {
                    BigDecimal actualValue = testingDataset.get(i).getActualConsumption();
                    actual[i] = actualValue.floatValue();
                }
                IngredientPredictionDTO predictionDTO = repository.getPredictionData(shopId,
                        end.plusDays(1),
                        ingredientId);
                float[] predictFeatures = {
                        predictionDTO.getIsWeekend(),
                        predictionDTO.getConsumptionLag1().floatValue(),
                        predictionDTO.getConsumptionLag7().floatValue(),
                        predictionDTO.getConsumptionLag30().floatValue(),
                        predictionDTO.getRelatedProductQuantityLag1()
                };
                predictedIngredients.add(IngredientPredictResponse.builder()
                        .ingredient(ingredientMapper.toResponse(ingredientMap.get(ingredientId)))
                        .predictConsumption(BigDecimal.valueOf(model.predict(new DMatrix(
                                predictFeatures,
                                1,
                                predictFeatures.length,
                                Float.NaN))[0][0]))
                        .metrics(evaluate(actual, predicted))
                        .build());
            }
            return predictedIngredients;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private ModelMetrics evaluate(
            float[] actual,
            float[] predicted
    ) {
        int n = actual.length;

        if (n == 0 || n != predicted.length) {
            throw new IllegalArgumentException(
                    "Invalid evaluation data"
            );
        }

        double mae = 0;
        double mse = 0;
        double mean = 0;

        for (float value : actual) {
            mean += value;
        }

        mean /= n;

        double ssTotal = 0;
        double ssResidual = 0;

        for (int i = 0; i < n; i++) {
            double error = actual[i] - predicted[i];

            mae += Math.abs(error);
            mse += error * error;

            ssResidual += error * error;
            ssTotal += Math.pow(actual[i] - mean, 2);
        }

        mae /= n;

        double rmse = Math.sqrt(mse / n);

        double r2 = ssTotal == 0
                ? Double.NaN
                : 1 - ssResidual / ssTotal;

        return new ModelMetrics(mae, rmse, r2);
    }

    private Booster trainModel(DMatrix dMatrix, HistoryDataType type) throws XGBoostError {

        Map<String, Object> params = new HashMap<>();

        params.put("objective", "reg:squarederror");// loss function
        params.put("eta", 0.1);//learning rate
        params.put("max_depth", 3);//n estimator
        params.put("subsample", 1);//sử dụng 100% dữ liệu
        params.put("colsample_bytree", 1);// sử dụng  100% features

        int numRounds = switch(type){
            case WEEK -> 10;
            case MONTH -> 50;
            case YEAR -> 50;
        };

        return XGBoost.train(
                dMatrix,
                params,
                numRounds,
                new HashMap<>(),
                null,
                null
        );
    }

    private DMatrix createDMatrix(List<IngredientTrainingDatasetDTO> dataset)
            throws XGBoostError {

        int rowCount = dataset.size();
        int columnCount = 5;

        float[] features = new float[rowCount * columnCount];
        float[] labels = new float[rowCount];

        for (int i = 0; i < rowCount; i++) {
            IngredientTrainingDatasetDTO dto = dataset.get(i);

            int offset = i * columnCount;

            features[offset] = dto.getIsWeekend();
            features[offset + 1] = dto.getConsumptionLag1().floatValue();
            features[offset + 2] = dto.getConsumptionLag7().floatValue();
            features[offset + 3] = dto.getConsumptionLag30().floatValue();
            features[offset + 4] = dto.getRelatedProductQuantityLag1();

            labels[i] = dto.getActualConsumption().floatValue();
        }

        DMatrix dMatrix = new DMatrix(features, rowCount, columnCount, Float.NaN);
        dMatrix.setLabel(labels);
        return dMatrix;
    }
}
