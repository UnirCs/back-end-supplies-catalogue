package com.unir.supplies.orders.service;

import com.unir.supplies.orders.controller.model.GetSupplyResponseDto;
import com.unir.supplies.orders.controller.model.WriteSupplyRequestDto;
import com.unir.supplies.orders.exception.SupplyNotFoundException;
import com.unir.supplies.orders.repository.SupplyJpaRepository;
import com.unir.supplies.orders.repository.model.Supply;
import com.unir.supplies.orders.utils.SupplyMapper;
import jakarta.json.JsonException;
import jakarta.json.JsonMergePatch;
import jakarta.json.JsonValue;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.datatype.jsonp.JSONPModule;

@RequiredArgsConstructor
@Service
@Slf4j
public class ModifySuppliesService {

    /**
     * Mapper propio para el merge patch. No se expone como bean porque el JsonMapper
     * autoconfigurado por Spring Boot es @Primary y ganaría la inyección, dejando
     * esta configuración sin efecto.
     * - JSONPModule se registra explícitamente: aporta el deserializador de JsonMergePatch
     *   y un builder a mano no descubre módulos por ServiceLoader.
     * - Jackson 3 desactiva FAIL_ON_UNKNOWN_PROPERTIES por defecto, así que se reactiva
     *   para seguir rechazando campos desconocidos como con Jackson 2.
     */
    private static final ObjectMapper PATCH_MAPPER = JsonMapper.builder()
            .addModule(new JSONPModule())
            .enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
            .build();

    private final SupplyJpaRepository supplyJpaRepository;
    private final SupplyMapper supplyMapper;

    @Transactional
    public GetSupplyResponseDto modifySupply(Integer supplyId, WriteSupplyRequestDto supplyDto) {
        Supply modifiedSupply = supplyMapper.asSupply(supplyId, supplyDto);
        modifiedSupply.setId(supplyId);
        Supply updatedSupply = supplyJpaRepository.save(modifiedSupply);
        return supplyMapper.asGetSupplyResponseDto(updatedSupply);
    }

    @Transactional
    public GetSupplyResponseDto modifySupply(Integer supplyId, String jsonPart) {
        //PATCH se implementa en este caso mediante Merge Patch: https://datatracker.ietf.org/doc/html/rfc7396
        GetSupplyResponseDto supply = supplyMapper
                .asGetSupplyResponseDto(
                        supplyJpaRepository
                                .findById(supplyId)
                                .orElseThrow(() -> new SupplyNotFoundException("Supply with ID " + supplyId + " not found.")));
        try {
            JsonMergePatch mergePatch = PATCH_MAPPER.readValue(jsonPart, JsonMergePatch.class); // ✅ Desde el patch entrante
            JsonValue actualSupply = PATCH_MAPPER.convertValue(supply, JsonValue.class);
            // Apply the patch to the actual supply
            JsonValue patchedSupplyNode = mergePatch.apply(actualSupply); // ✅ Aplicando al supply actual
            GetSupplyResponseDto patchedSupply = PATCH_MAPPER.convertValue(patchedSupplyNode, GetSupplyResponseDto.class);
            patchedSupply.setId(supplyId);
            Supply savedSupply = supplyJpaRepository.save(supplyMapper.asSupply(patchedSupply));
            return supplyMapper.asGetSupplyResponseDto(savedSupply);
        } catch (JacksonException | JsonException e) {
            log.error("Error processing JSON patch for supply ID {}: {}", supplyId, e.getMessage(), e);
            throw new RuntimeException("Error processing JSON patch", e);
        }
    }
}
