package com.unir.supplies.catalogue.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.fge.jsonpatch.JsonPatchException;
import com.github.fge.jsonpatch.mergepatch.JsonMergePatch;
import com.unir.supplies.catalogue.controller.model.GetSupplyResponseDto;
import com.unir.supplies.catalogue.controller.model.WriteSupplyRequestDto;
import com.unir.supplies.catalogue.exception.SupplyNotFoundException;
import com.unir.supplies.catalogue.repository.SupplyRepository;
import com.unir.supplies.catalogue.repository.model.Supply;
import com.unir.supplies.catalogue.utils.SupplyMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
@Service
@Slf4j
public class ModifySuppliesService {

    private final SupplyRepository supplyRepository;
    private final SupplyMapper supplyMapper;
    private final ObjectMapper objectMapper;

    @Transactional
    public GetSupplyResponseDto modifySupply(Integer supplyId, WriteSupplyRequestDto supplyDto) {
        Supply modifiedSupply = supplyMapper.asSupply(supplyId, supplyDto);
        modifiedSupply.setId(supplyId);
        Supply updatedSupply = supplyRepository.save(modifiedSupply);
        return supplyMapper.asGetSupplyResponseDto(updatedSupply);
    }

    @Transactional
    public GetSupplyResponseDto modifySupply(Integer supplyId, String jsonPart) {
        //PATCH se implementa en este caso mediante Merge Patch: https://datatracker.ietf.org/doc/html/rfc7386
        GetSupplyResponseDto supply = supplyMapper
                .asGetSupplyResponseDto(
                        supplyRepository
                                .findById(supplyId)
                                .orElseThrow(() -> new SupplyNotFoundException("Supply with ID " + supplyId + " not found.")));
        try {
            JsonNode patch = objectMapper.readTree(jsonPart);
            JsonNode actualSupply = objectMapper.valueToTree(supply);
            JsonMergePatch mergePatch = JsonMergePatch.fromJson(patch); // ✅ Desde el patch entrante
            // Apply the patch to the actual supply
            JsonNode patchedSupplyNode = mergePatch.apply(actualSupply); // ✅ Aplicando al supply actual
            GetSupplyResponseDto patchedSupply = objectMapper.treeToValue(patchedSupplyNode, GetSupplyResponseDto.class);
            patchedSupply.setId(supplyId);
            Supply savedSupply = supplyRepository.save(supplyMapper.asSupply(patchedSupply));
            return supplyMapper.asGetSupplyResponseDto(savedSupply);
        } catch (JsonProcessingException | JsonPatchException e) {
            log.error("Error processing JSON patch for supply ID {}: {}", supplyId, e.getMessage(), e);
            throw new RuntimeException("Error processing JSON patch", e);
        }
    }
}
