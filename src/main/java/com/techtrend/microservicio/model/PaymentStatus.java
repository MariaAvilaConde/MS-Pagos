package com.techtrend.microservicio.model;

/**
 * Enumeración que representa los diferentes estados de un pago
 * 
 * @author TechTrend Team
 * @version 1.0.0
 */
public enum PaymentStatus {
    PENDING("Pendiente"),
    APPROVED("Aprobado"),
    REJECTED("Rechazado"),
    CANCELLED("Cancelado");

    private final String description;

    PaymentStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}