package com.example.SmartRestaurant;


import ml.dmlc.xgboost4j.java.Booster;
import ml.dmlc.xgboost4j.java.DMatrix;
import ml.dmlc.xgboost4j.java.XGBoost;

import java.util.HashMap;
import java.util.Map;

public class XGBoostTest {

    public static void main(String[] args) throws Exception {

        // Dataset mẫu: 4 samples, 2 features
        float[] trainData = {
                1, 10,
                2, 20,
                3, 30,
                4, 40
        };

        float[] labels = {
                10, 20, 30, 40
        };

        DMatrix trainMatrix = new DMatrix(
                trainData,
                4,
                2,
                Float.NaN
        );

        trainMatrix.setLabel(labels);

        Map<String, Object> params = new HashMap<>();
        params.put("objective", "reg:squarederror");
        params.put("max_depth", 2);
        params.put("eta", 0.1);
        params.put("lambda", 1.0);

        Booster booster = XGBoost.train(
                trainMatrix,
                params,
                10,
                new HashMap<>(),
                null,
                null
        );

        float[][] predictions = booster.predict(trainMatrix);

        for (float[] prediction : predictions) {
            System.out.println("Prediction: " + prediction[0]);
        }

        booster.dispose();
        trainMatrix.dispose();
    }
}

