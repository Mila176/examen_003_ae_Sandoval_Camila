package com.example.inventory_config_service.repository

import com.example.inventory_config_service.entity.InventoryRule
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface InventoryRuleRepository : JpaRepository<InventoryRule, Long> {

    fun findByIsActiveTrue(): List<InventoryRule>

    fun findByNameContainingIgnoreCase(name: String): List<InventoryRule>
}
