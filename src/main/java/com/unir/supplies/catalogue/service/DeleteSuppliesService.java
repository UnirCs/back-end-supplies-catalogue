package com.unir.supplies.catalogue.service;

import com.unir.supplies.catalogue.exception.SupplyNotFoundException;
import com.unir.supplies.catalogue.repository.SupplyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
@Service
public class DeleteSuppliesService {

    private final SupplyRepository supplyRepository;

    @Transactional
    public void deleteSupply(int supplyId) {
        if (!supplyRepository.existsById(supplyId)) {
            throw new SupplyNotFoundException("Supply with ID " + supplyId + " does not exist.");
        }
        supplyRepository.deleteById(supplyId);
    }
}
