package com.techtrend.microservicio.service.impl;

import com.techtrend.microservicio.model.Payment;
import com.techtrend.microservicio.model.PaymentStatus;
import com.techtrend.microservicio.repository.PaymentRepository;
import com.techtrend.microservicio.service.PaymentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Implementación del servicio de pagos
 * 
 * @author TechTrend Team
 * @version 1.0.0
 */
@Service
@Transactional
public class PaymentServiceImpl implements PaymentService {

    private static final Logger logger = LoggerFactory.getLogger(PaymentServiceImpl.class);

    private final PaymentRepository paymentRepository;

    @Autowired
    public PaymentServiceImpl(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    @Override
    public Payment createPayment(Payment payment) {
        logger.info("Creando nuevo pago con referencia: {}", payment.getReferenceNumber());
        
        // Validar que el número de referencia no exista
        if (existsByReferenceNumber(payment.getReferenceNumber())) {
            throw new IllegalArgumentException("Ya existe un pago con el número de referencia: " + payment.getReferenceNumber());
        }

        // Validar datos básicos
        validatePaymentData(payment);

        // Establecer estado inicial
        payment.setStatus(PaymentStatus.PENDING);
        payment.setCreatedAt(LocalDateTime.now());

        Payment savedPayment = paymentRepository.save(payment);
        logger.info("Pago creado exitosamente con ID: {}", savedPayment.getId());
        
        return savedPayment;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Payment> findPaymentById(Long id) {
        logger.debug("Buscando pago por ID: {}", id);
        return paymentRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Payment> findPaymentByReferenceNumber(String referenceNumber) {
        logger.debug("Buscando pago por número de referencia: {}", referenceNumber);
        return paymentRepository.findByReferenceNumber(referenceNumber);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Payment> findAllPayments() {
        logger.debug("Obteniendo todos los pagos");
        return paymentRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Payment> findPaymentsByPayerEmail(String payerEmail) {
        logger.debug("Buscando pagos por email del pagador: {}", payerEmail);
        return paymentRepository.findByPayerEmailOrderByCreatedAtDesc(payerEmail);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Payment> findPaymentsByStatus(PaymentStatus status) {
        logger.debug("Buscando pagos por estado: {}", status);
        return paymentRepository.findByStatusOrderByCreatedAtDesc(status);
    }

    @Override
    public Payment processPayment(Long paymentId, boolean approved) {
        logger.info("Procesando pago ID: {}, aprobado: {}", paymentId, approved);
        
        Optional<Payment> paymentOpt = findPaymentById(paymentId);
        if (paymentOpt.isEmpty()) {
            throw new IllegalArgumentException("No se encontró el pago con ID: " + paymentId);
        }

        Payment payment = paymentOpt.get();
        
        // Validar que el pago pueda ser procesado
        if (payment.getStatus() != PaymentStatus.PENDING) {
            throw new IllegalArgumentException("El pago ya fue procesado. Estado actual: " + payment.getStatus());
        }

        // Aplicar lógica de negocio para determinar aprobación
        PaymentStatus newStatus = determinePaymentStatus(payment, approved);
        payment.setStatus(newStatus);

        Payment processedPayment = paymentRepository.save(payment);
        logger.info("Pago procesado exitosamente. Nuevo estado: {}", newStatus);
        
        return processedPayment;
    }

    @Override
    public Payment cancelPayment(Long paymentId) {
        logger.info("Cancelando pago ID: {}", paymentId);
        
        Optional<Payment> paymentOpt = findPaymentById(paymentId);
        if (paymentOpt.isEmpty()) {
            throw new IllegalArgumentException("No se encontró el pago con ID: " + paymentId);
        }

        Payment payment = paymentOpt.get();
        
        // Solo se pueden cancelar pagos pendientes
        if (payment.getStatus() != PaymentStatus.PENDING) {
            throw new IllegalArgumentException("Solo se pueden cancelar pagos pendientes. Estado actual: " + payment.getStatus());
        }

        payment.setStatus(PaymentStatus.CANCELLED);
        Payment cancelledPayment = paymentRepository.save(payment);
        
        logger.info("Pago cancelado exitosamente");
        return cancelledPayment;
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal calculateTotalApprovedAmount() {
        logger.debug("Calculando total de pagos aprobados");
        BigDecimal total = paymentRepository.calculateTotalApprovedAmount();
        return total != null ? total : BigDecimal.ZERO;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Payment> findPaymentsBetweenDates(LocalDateTime startDate, LocalDateTime endDate) {
        logger.debug("Buscando pagos entre fechas: {} - {}", startDate, endDate);
        return paymentRepository.findByCreatedAtBetween(startDate, endDate);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByReferenceNumber(String referenceNumber) {
        return paymentRepository.existsByReferenceNumber(referenceNumber);
    }

    /**
     * Valida los datos básicos del pago
     */
    private void validatePaymentData(Payment payment) {
        if (payment.getAmount() == null || payment.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El monto debe ser mayor a cero");
        }

        if (payment.getReferenceNumber() == null || payment.getReferenceNumber().trim().isEmpty()) {
            throw new IllegalArgumentException("El número de referencia es obligatorio");
        }

        if (payment.getPayerEmail() == null || payment.getPayerEmail().trim().isEmpty()) {
            throw new IllegalArgumentException("El email del pagador es obligatorio");
        }

        if (payment.getDescription() == null || payment.getDescription().trim().isEmpty()) {
            throw new IllegalArgumentException("La descripción es obligatoria");
        }
    }

    /**
     * Determina el estado del pago basado en la lógica de negocio
     */
    private PaymentStatus determinePaymentStatus(Payment payment, boolean approved) {
        if (!approved) {
            return PaymentStatus.REJECTED;
        }

        // Lógica de negocio para aprobación automática
        // Ejemplo: rechazar pagos mayores a $10,000
        if (payment.getAmount().compareTo(new BigDecimal("10000")) > 0) {
            logger.warn("Pago rechazado automáticamente por monto elevado: {}", payment.getAmount());
            return PaymentStatus.REJECTED;
        }

        return PaymentStatus.APPROVED;
    }
}