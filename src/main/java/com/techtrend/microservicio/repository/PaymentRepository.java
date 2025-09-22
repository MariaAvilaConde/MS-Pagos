package com.techtrend.microservicio.repository;

import com.techtrend.microservicio.model.Payment;
import com.techtrend.microservicio.model.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repositorio para la gestión de pagos
 * 
 * @author TechTrend Team
 * @version 1.0.0
 */
@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    /**
     * Busca un pago por su número de referencia
     * 
     * @param referenceNumber número de referencia del pago
     * @return Optional con el pago encontrado
     */
    Optional<Payment> findByReferenceNumber(String referenceNumber);

    /**
     * Busca pagos por email del pagador
     * 
     * @param payerEmail email del pagador
     * @return lista de pagos
     */
    List<Payment> findByPayerEmailOrderByCreatedAtDesc(String payerEmail);

    /**
     * Busca pagos por estado
     * 
     * @param status estado del pago
     * @return lista de pagos
     */
    List<Payment> findByStatusOrderByCreatedAtDesc(PaymentStatus status);

    /**
     * Busca pagos en un rango de fechas
     * 
     * @param startDate fecha inicio
     * @param endDate fecha fin
     * @return lista de pagos
     */
    @Query("SELECT p FROM Payment p WHERE p.createdAt BETWEEN :startDate AND :endDate ORDER BY p.createdAt DESC")
    List<Payment> findByCreatedAtBetween(@Param("startDate") LocalDateTime startDate, 
                                        @Param("endDate") LocalDateTime endDate);

    /**
     * Busca pagos por monto mayor o igual al especificado
     * 
     * @param amount monto mínimo
     * @return lista de pagos
     */
    List<Payment> findByAmountGreaterThanEqualOrderByAmountDesc(BigDecimal amount);

    /**
     * Cuenta pagos por estado
     * 
     * @param status estado del pago
     * @return cantidad de pagos
     */
    long countByStatus(PaymentStatus status);

    /**
     * Calcula el total de pagos aprobados
     * 
     * @return suma total de pagos aprobados
     */
    @Query("SELECT COALESCE(SUM(p.amount), 0) FROM Payment p WHERE p.status = 'APPROVED'")
    BigDecimal calculateTotalApprovedAmount();

    /**
     * Verifica si existe un pago con el número de referencia especificado
     * 
     * @param referenceNumber número de referencia
     * @return true si existe, false en caso contrario
     */
    boolean existsByReferenceNumber(String referenceNumber);
}