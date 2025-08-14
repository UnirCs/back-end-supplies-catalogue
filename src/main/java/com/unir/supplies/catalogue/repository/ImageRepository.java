package com.unir.supplies.catalogue.repository;

import com.unir.supplies.catalogue.repository.model.SupplyImage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ImageRepository extends JpaRepository<SupplyImage, Integer> {

    List<SupplyImage> findBySupplyId(Integer supplyId);

    @Modifying
    @Query(nativeQuery = true, value = "DELETE FROM image WHERE supply_id = ?1")
    void deleteBySupplyId(Integer supplyId);

}
