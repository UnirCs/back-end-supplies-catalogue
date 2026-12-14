package com.unir.supplies.orders.service;

import com.unir.supplies.orders.exception.InsufficientStockException;
import com.unir.supplies.orders.exception.SupplyNotFoundException;
import com.unir.supplies.orders.repository.SupplyJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
@Service
public class ReserveStockService {

    private final SupplyJpaRepository supplyJpaRepository;

    @Transactional
    public void reserveStock(Integer supplyId, Integer quantity) {
        if (supplyJpaRepository.decreaseStock(supplyId, validQuantity(quantity)) == 0) {
            // 0 filas: o el producto no existe o no hay stock suficiente
            if (!supplyJpaRepository.existsById(supplyId)) {
                throw new SupplyNotFoundException("Supply with ID " + supplyId + " not found.");
            }
            throw new InsufficientStockException("Insufficient stock for supply with ID " + supplyId + ".");
        }
    }

    @Transactional
    public void releaseStock(Integer supplyId, Integer quantity) {
        if (supplyJpaRepository.increaseStock(supplyId, validQuantity(quantity)) == 0) {
            throw new SupplyNotFoundException("Supply with ID " + supplyId + " not found.");
        }
    }

    // Sin esta guarda una cantidad negativa invertiría la operación
    private int validQuantity(Integer quantity) {
        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than 0.");
        }
        return quantity;
    }
}
