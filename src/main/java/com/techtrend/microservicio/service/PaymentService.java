package com.techtrend.microservicio.service;

import com.techtrend.microservicio.model.Payment;
import com.techtrend.microservicio.model.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Interfaz del servicio de pagos
 * 
 * @author TechTrend Team
 * @version 1.0.0
 */
public interface PaymentService {

    /**
     * Crea un nuevo pago
     * 
     * @param payment datos del pago
     * @return pago creado
     * @throws IllegalArgumentException si los datos son inválidos
     */
    Payment createPayment(Payment payment);

    /**
     * Busca un pago por ID
     * 
     * @param id identificador del pago
     * @return Optional con el pago encontrado
     */
    Optional<Payment> findPaymentById(Long id);

    /**
     * Busca un pago por número de referencia
     * 
     * @param referenceNumber número de referencia
     * @return Optional con el pago encontrado
     */
    Optional<Payment> findPaymentByReferenceNumber(String referenceNumber);

    /**
     * Obtiene todos los pagos
     * 
     * @return lista de pagos
     */
    List<Payment> findAllPayments();

    /**
     * Busca pagos por email del pagador
     * 
     * @param payerEmail email del pagador
     * @return lista de pagos
     */
    List<Payment> findPaymentsByPayerEmail(String payerEmail);

    /**
     * Busca pagos por estado
     * 
     * @param status estado del pago
     * @return lista de pagos
     */
    List<Payment> findPaymentsByStatus(PaymentStatus status);

    /**
     * Procesa un pago (aprueba o rechaza)
     * 
     * @param paymentId ID del pago
     * @param approved true para aprobar, false para rechazar
     * @return pago actualizado
     * @throws IllegalArgumentException si el pago no existe o no puede ser procesado
     */
    Payment processPayment(Long paymentId, boolean approved);

    /**
     * Cancela un pago
     * 
     * @param paymentId ID del pago
     * @return pago cancelado
     * @throws IllegalArgumentException si el pago no existe o no puede ser cancelado
     */
    Payment cancelPayment(Long paymentId);

    /**
     * Calcula el total de pagos aprobados
     * 
     * @return monto total de pagos aprobados
     */
    BigDecimal calculateTotalApprovedAmount();

    /**
     * Busca pagos en un rango de fechas
     * 
     * @param startDate fecha inicio
     * @param endDate fecha fin
     * @return lista de pagos
     */
    List<Payment> findPaymentsBetweenDates(LocalDateTime startDate, LocalDateTime endDate);

    /**
     * Valida si un número de referencia ya existe
     * 
     * @param referenceNumber número de referencia
     * @return true si existe, false en caso contrario
     */
    boolean existsByReferenceNumber(String referenceNumber);
}