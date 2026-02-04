package com.example.inventory_config_service.service

import com.example.inventory_config_service.dto.InventoryRuleRequest
import com.example.inventory_config_service.dto.InventoryRuleResponse
import com.example.inventory_config_service.exception.NotFoundException
import com.example.inventory_config_service.exception.UnauthorizedActionException
import com.example.inventory_config_service.mapper.InventoryRuleMapper
import com.example.inventory_config_service.repository.InventoryRuleRepository
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.stereotype.Service
import java.time.LocalDateTime

@Service
class InventoryRuleService(
    private val repository: InventoryRuleRepository,
    private val mapper: InventoryRuleMapper
) {

    fun findAll(): List<InventoryRuleResponse> {
        return repository.findAll().map { mapper.toResponse(it) }
    }

    fun findById(id: Long): InventoryRuleResponse {
        val rule = repository.findById(id)
            .orElseThrow { NotFoundException("Rule with id $id not found") }
        return mapper.toResponse(rule)
    }

    fun create(request: InventoryRuleRequest): InventoryRuleResponse {
        val userId = extractUserId()
        val entity = mapper.toEntity(request, userId)
        val saved = repository.save(entity)
        return mapper.toResponse(saved)
    }

    fun update(id: Long, request: InventoryRuleRequest): InventoryRuleResponse {
        val userId = extractUserId()
        val entity = repository.findById(id)
            .orElseThrow { NotFoundException("Rule with id $id not found") }
        mapper.updateEntity(entity, request, userId)
        val saved = repository.save(entity)
        return mapper.toResponse(saved)
    }

    fun toggle(id: Long): InventoryRuleResponse {
        val userId = extractUserId()
        val entity = repository.findById(id)
            .orElseThrow { NotFoundException("Rule with id $id not found") }
        entity.isActive = !entity.isActive
        entity.updatedBy = userId
        entity.updatedAt = LocalDateTime.now()
        val saved = repository.save(entity)
        return mapper.toResponse(saved)
    }

    fun delete(id: Long) {
        val userId = extractUserId()
        val entity = repository.findById(id)
            .orElseThrow { NotFoundException("Rule with id $id not found") }
        println("User $userId deleted rule with id $id")
        repository.delete(entity)
    }

    private fun extractUserId(): String {
        val context = SecurityContextHolder.getContext()
        val authentication = context.authentication
        if (authentication == null) {
            throw UnauthorizedActionException("No authentication found")
        }
        val jwt = authentication.principal as? Jwt
            ?: throw UnauthorizedActionException("No valid JWT token found")
        
        return jwt.getClaimAsString("sub")
            ?: throw UnauthorizedActionException("User ID (sub) not found in token")
    }
}
