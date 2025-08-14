package com.unir.supplies.catalogue.repository;

import com.unir.supplies.catalogue.repository.model.SupplySpecification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SpecificationRepository extends JpaRepository<SupplySpecification, Integer> {

    List<SupplySpecification> findBySupplyId(Integer supplyId);

    @Modifying
    @Query(nativeQuery = true, value = "DELETE FROM spec WHERE supply_id = ?1")
    void deleteBySupplyId(Integer supplyId);

}
