package com.example.SmartRestaurant.repository;

import com.example.SmartRestaurant.common.enums.IngredientStatus;
import com.example.SmartRestaurant.entity.IngredientEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Set;

@Repository
public interface IngredientRepository extends JpaRepository<IngredientEntity, Long> {
    boolean existsByNameAndShopId(String name, Long parentId);

    boolean existsByNameAndShopIdAndIdNot(String name, Long shopId, Long id);

    @Query("select i from IngredientEntity i " +
            "where i.shop.id=:shop_id " +
            "order by i.minStock-i.currentStock desc")
    Page<IngredientEntity> findAllByShopId(@Param("shop_id") Long shopId, Pageable pageable);

    @Query("select i from IngredientEntity i " +
            "where i.shop.id=:shop_id and i.status=:status " +
            "order by i.minStock-i.currentStock  desc")
    Page<IngredientEntity>  findAllByShopIdAndStatus(@Param("shop_id") Long shopId, @Param("status") IngredientStatus status, Pageable pageable);

    Set<IngredientEntity> findAllByIdInAndShopId(Set<Long> ingredientIds, Long shopId);

    Set<IngredientEntity> findAllByIdInAndShopIdAndStatus(Set<Long> ingredientIds, Long id, IngredientStatus active);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
                SELECT i
                FROM IngredientEntity i
                WHERE i.id IN :ids
                ORDER BY i.id
            """)
    List<IngredientEntity> findAllByIdsForUpdate(
            @Param("ids") Set<Long> ids
    );
}
