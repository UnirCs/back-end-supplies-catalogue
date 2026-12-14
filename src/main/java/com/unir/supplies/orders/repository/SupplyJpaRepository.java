package com.unir.supplies.orders.repository;

import com.unir.supplies.orders.repository.model.Supply;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SupplyJpaRepository extends
        JpaRepository<Supply, Integer>,
        JpaSpecificationExecutor<Supply>,
        PagingAndSortingRepository<Supply, Integer> {

    // Consulta con JPQL
    @Query("SELECT s FROM Supply s WHERE s.stock > 0")
    List<Supply> findAvailableSupplies();

    // Consulta nativa SQL equivalente a la anterior
    @Query(
            value = "SELECT * FROM supply WHERE stock > 0",
            nativeQuery = true)
    List<Supply> findAvailableSuppliesNative();

    // Consulta con JPQL
    @Query("SELECT s FROM Supply s " +
            "LEFT JOIN FETCH s.specifications " +
            "LEFT JOIN FETCH s.images")
    List<Supply> findAllWithDetails();

    // Consulta nativa SQL equivalente a la anterior
    @Query(
            value = "SELECT s.* FROM supply s " +
                    "LEFT JOIN spec ss ON s.id = ss.supply_id " +
                    "LEFT JOIN image si ON s.id = si.supply_id",
            nativeQuery = true)
    List<Supply> findAllWithDetailsNative();

    // Consulta por derivacion de nombre de metodo
    List<Supply> findByTypeIgnoreCase(String type);

    // Consulta por derivacion de nombre de metodo
    List<Supply> findByNameContainingIgnoreCase(String name);

    // Decremento atómico: la comprobación y la resta ocurren en una sola sentencia,
    // así que dos reservas concurrentes no pueden pisarse ni dejar stock negativo
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE Supply s SET s.stock = s.stock - :quantity WHERE s.id = :supplyId AND s.stock >= :quantity")
    int decreaseStock(@Param("supplyId") Integer supplyId, @Param("quantity") int quantity);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE Supply s SET s.stock = s.stock + :quantity WHERE s.id = :supplyId")
    int increaseStock(@Param("supplyId") Integer supplyId, @Param("quantity") int quantity);
}
