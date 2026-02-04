package com.example.inventory_config_service.mapper

import com.example.inventory_config_service.dto.InventoryRuleRequest
import com.example.inventory_config_service.dto.InventoryRuleResponse
import com.example.inventory_config_service.entity.InventoryRule
import org.springframework.stereotype.Component

@Component
class InventoryRuleMapper {

    fun toEntity(request: InventoryRuleRequest, userId: String): InventoryRule {
        return InventoryRule(
            name = request.name,
            description = request.description,
            isActive = request.isActive,
            updatedBy = userId
        )
    }

    fun toResponse(entity: InventoryRule): InventoryRuleResponse {
        return InventoryRuleResponse(
            id = entity.id!!,
            name = entity.name,
            description = entity.description,
            isActive = entity.isActive,
            updatedBy = entity.updatedBy,
            createdAt = entity.createdAt,
            updatedAt = entity.updatedAt
        )
    }

    fun updateEntity(entity: InventoryRule, request: InventoryRuleRequest, userId: String): InventoryRule {
        entity.name = request.name
        entity.description = request.description
        entity.isActive = request.isActive
        entity.updatedBy = userId
        entity.updatedAt = java.time.LocalDateTime.now()
        return entity
    }
}
