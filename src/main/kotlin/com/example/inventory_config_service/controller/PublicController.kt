package com.example.inventory_config_service.controller

import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.time.LocalDateTime

data class HealthResponse(
    val status: String = "OK",
    val timestamp: LocalDateTime = LocalDateTime.now()
)

@RestController
@RequestMapping("/public")
class PublicController {

    @GetMapping("/health")
    fun health(): ResponseEntity<HealthResponse> {
        return ResponseEntity.ok(HealthResponse())
    }
}
