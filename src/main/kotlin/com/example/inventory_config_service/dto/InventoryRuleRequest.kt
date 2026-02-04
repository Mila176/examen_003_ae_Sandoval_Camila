package com.example.inventory_config_service.dto

import jakarta.validation.constraints.NotBlank

data class InventoryRuleRequest(
    @field:NotBlank(message = "Name is required")
    val name: String,

    val description: String? = null,

    val isActive: Boolean = true
)
