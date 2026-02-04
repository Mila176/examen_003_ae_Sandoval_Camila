package com.example.inventory_config_service.controller

import com.example.inventory_config_service.dto.InventoryRuleRequest
import com.example.inventory_config_service.dto.InventoryRuleResponse
import com.example.inventory_config_service.service.InventoryRuleService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/rules")
class InventoryRuleController(
    private val service: InventoryRuleService
) {

    @GetMapping
    fun getAll(): ResponseEntity<List<InventoryRuleResponse>> {
        return ResponseEntity.ok(service.findAll())
    }

    @GetMapping("/{id}")
    fun getById(@PathVariable id: Long): ResponseEntity<InventoryRuleResponse> {
        return ResponseEntity.ok(service.findById(id))
    }

    @PostMapping
    fun create(@Valid @RequestBody request: InventoryRuleRequest): ResponseEntity<InventoryRuleResponse> {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request))
    }

    @PutMapping("/{id}")
    fun update(
        @PathVariable id: Long,
        @Valid @RequestBody request: InventoryRuleRequest
    ): ResponseEntity<InventoryRuleResponse> {
        return ResponseEntity.ok(service.update(id, request))
    }

    @PatchMapping("/{id}/toggle")
    fun toggle(@PathVariable id: Long): ResponseEntity<InventoryRuleResponse> {
        return ResponseEntity.ok(service.toggle(id))
    }

    @DeleteMapping("/{id}")
    fun delete(@PathVariable id: Long): ResponseEntity<Void> {
        service.delete(id)
        return ResponseEntity.noContent().build()
    }
}
