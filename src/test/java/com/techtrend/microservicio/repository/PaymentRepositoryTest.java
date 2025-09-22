package com.techtrend.microservicio.repository;

import com.techtrend.microservicio.model.Payment;
import com.techtrend.microservicio.model.PaymentStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;

/**
 * Pruebas de integración para PaymentRepository
 * 
 * @author TechTrend Team
 * @version 1.0.0
 */
@DataJpaTest
@ActiveProfiles("test")
@DisplayName("PaymentRepository - Pruebas de Integración")
class PaymentRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private PaymentRepository paymentRepository;

    private Payment validPayment;

    @BeforeEach
    void setUp() {
        validPayment = new Payment();
        validPayment.setReferenceNumber("PAY000001");
        validPayment.setAmount(new BigDecimal("100.00"));
        validPayment.setDescription("Pago de prueba");
        validPayment.setPayerEmail("test@example.com");
        validPayment.setStatus(PaymentStatus.PENDING);
        validPayment.setCreatedAt(LocalDateTime.now());
    }

    @Test
    @DisplayName("Debe guardar y recuperar pago exitosamente")
    void debeGuardarYRecuperarPagoExitosamente() {
        // When
        Payment savedPayment = paymentRepository.save(validPayment);

        // Then
        assertThat(savedPayment).isNotNull();
        assertThat(savedPayment.getId()).isNotNull();
        assertThat(savedPayment.getReferenceNumber()).isEqualTo("PAY001");
        assertThat(savedPayment.getAmount()).isEqualTo(new BigDecimal("100.00"));
        assertThat(savedPayment.getStatus()).isEqualTo(PaymentStatus.PENDING);
    }

    @ParameterizedTest
    @DisplayName("Debe buscar pagos por número de referencia con diferentes valores")
    @CsvSource({
        "PAY000001, 100.00, test@example.com",
        "PAY000002, 250.50, user@example.com", 
        "PAY000003, 999.99, admin@example.com",
        "PAY000004, 50.25, customer@example.com"
    })
    void debeBuscarPagosPorNumeroDeReferenciaConDiferentesValores(String refNumber, String amount, String email) {
        // Given
        Payment payment = new Payment();
        payment.setReferenceNumber(refNumber);
        payment.setAmount(new BigDecimal(amount));
        payment.setPayerEmail(email);
        payment.setDescription("Pago de prueba");
        payment.setStatus(PaymentStatus.PENDING);
        payment.setCreatedAt(LocalDateTime.now());
        
        entityManager.persistAndFlush(payment);

        // When
        Optional<Payment> foundPayment = paymentRepository.findByReferenceNumber(refNumber);

        // Then
        assertThat(foundPayment).isPresent();
        assertThat(foundPayment.get().getReferenceNumber()).isEqualTo(refNumber);
        assertThat(foundPayment.get().getAmount()).isEqualTo(new BigDecimal(amount));
        assertThat(foundPayment.get().getPayerEmail()).isEqualTo(email);
    }

    @Test
    @DisplayName("Debe retornar Optional vacío para número de referencia inexistente")
    void debeRetornarOptionalVacioParaNumeroDeReferenciaInexistente() {
        // When
        Optional<Payment> foundPayment = paymentRepository.findByReferenceNumber("INEXISTENTE");

        // Then
        assertThat(foundPayment).isEmpty();
    }

    @Test
    @DisplayName("Debe buscar pagos por email del pagador ordenados por fecha de creación")
    void debeBuscarPagosPorEmailDelPagadorOrdenadosPorFechaDeCreacion() {
        // Given
        LocalDateTime now = LocalDateTime.now();
        
        Payment payment1 = createPayment("PAY000001", "100.00", "test@example.com", now.minusHours(2));
        Payment payment2 = createPayment("PAY000002", "200.00", "test@example.com", now.minusHours(1));
        Payment payment3 = createPayment("PAY000003", "300.00", "test@example.com", now);
        
        entityManager.persistAndFlush(payment1);
        entityManager.persistAndFlush(payment2);
        entityManager.persistAndFlush(payment3);

        // When
        List<Payment> payments = paymentRepository.findByPayerEmailOrderByCreatedAtDesc("test@example.com");

        // Then
        assertThat(payments).hasSize(3);
        assertThat(payments.get(0).getReferenceNumber()).isEqualTo("PAY000003"); // Más reciente primero
        assertThat(payments.get(1).getReferenceNumber()).isEqualTo("PAY000002");
        assertThat(payments.get(2).getReferenceNumber()).isEqualTo("PAY000001");
    }

    @ParameterizedTest
    @DisplayName("Debe buscar pagos por diferentes estados correctamente")
    @EnumSource(PaymentStatus.class)
    void debeBuscarPagosPorDiferentesEstadosCorrectamente(PaymentStatus status) {
        // Given
        Payment payment = new Payment();
        payment.setReferenceNumber("PAY000001");
        payment.setAmount(new BigDecimal("100.00"));
        payment.setPayerEmail("test@example.com");
        payment.setDescription("Pago de prueba");
        payment.setStatus(status);
        payment.setCreatedAt(LocalDateTime.now());
        
        entityManager.persistAndFlush(payment);

        // When
        List<Payment> payments = paymentRepository.findByStatusOrderByCreatedAtDesc(status);

        // Then
        assertThat(payments).hasSize(1);
        assertThat(payments.get(0).getStatus()).isEqualTo(status);
    }

    @Test
    @DisplayName("Debe buscar pagos en rango de fechas correctamente")
    void debeBuscarPagosEnRangoDeFechasCorrectamente() {
        // Given
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startDate = now.minusDays(1);
        LocalDateTime endDate = now.plusDays(1);
        
        Payment paymentInRange = createPayment("PAY000001", "100.00", "test@example.com", now);
        Payment paymentOutOfRange = createPayment("PAY000002", "200.00", "test@example.com", now.minusDays(2));
        
        entityManager.persistAndFlush(paymentInRange);
        entityManager.persistAndFlush(paymentOutOfRange);

        // When
        List<Payment> payments = paymentRepository.findByCreatedAtBetween(startDate, endDate);

        // Then
        assertThat(payments).hasSize(1);
        assertThat(payments.get(0).getReferenceNumber()).isEqualTo("PAY000001");
    }

    @ParameterizedTest
    @DisplayName("Debe buscar pagos por monto mayor o igual correctamente")
    @CsvSource({
        "100.00, 3", // Buscar >= 100, debe encontrar 3 pagos
        "250.00, 2", // Buscar >= 250, debe encontrar 2 pagos  
        "500.00, 1", // Buscar >= 500, debe encontrar 1 pago
        "1000.00, 0" // Buscar >= 1000, no debe encontrar ninguno
    })
    void debeBuscarPagosPorMontoMayorOIgualCorrectamente(String minAmount, int expectedCount) {
        // Given
        Payment payment1 = createPayment("PAY000001", "100.00", "test@example.com", LocalDateTime.now());
        Payment payment2 = createPayment("PAY000002", "250.00", "test@example.com", LocalDateTime.now());
        Payment payment3 = createPayment("PAY000003", "500.00", "test@example.com", LocalDateTime.now());
        
        entityManager.persistAndFlush(payment1);
        entityManager.persistAndFlush(payment2);
        entityManager.persistAndFlush(payment3);

        // When
        List<Payment> payments = paymentRepository.findByAmountGreaterThanEqualOrderByAmountDesc(new BigDecimal(minAmount));

        // Then
        assertThat(payments).hasSize(expectedCount);
        if (expectedCount > 0) {
            // Verificar que están ordenados por monto descendente
            for (int i = 0; i < payments.size() - 1; i++) {
                assertThat(payments.get(i).getAmount()).isGreaterThanOrEqualTo(payments.get(i + 1).getAmount());
            }
        }
    }

    @ParameterizedTest
    @DisplayName("Debe contar pagos por estado correctamente")
    @CsvSource({
        "PENDING, 2",
        "APPROVED, 1", 
        "REJECTED, 1",
        "CANCELLED, 0"
    })
    void debeContarPagosPorEstadoCorrectamente(PaymentStatus status, long expectedCount) {
        // Given
        Payment payment1 = createPaymentWithStatus("PAY000001", PaymentStatus.PENDING);
        Payment payment2 = createPaymentWithStatus("PAY000002", PaymentStatus.PENDING);
        Payment payment3 = createPaymentWithStatus("PAY000003", PaymentStatus.APPROVED);
        Payment payment4 = createPaymentWithStatus("PAY000004", PaymentStatus.REJECTED);
        
        entityManager.persistAndFlush(payment1);
        entityManager.persistAndFlush(payment2);
        entityManager.persistAndFlush(payment3);
        entityManager.persistAndFlush(payment4);

        // When
        long count = paymentRepository.countByStatus(status);

        // Then
        assertThat(count).isEqualTo(expectedCount);
    }

    @Test
    @DisplayName("Debe calcular total de pagos aprobados correctamente")
    void debeCalcularTotalDePagosAprobadosCorrectamente() {
        // Given
        Payment payment1 = createPaymentWithStatus("PAY000001", PaymentStatus.APPROVED);
        payment1.setAmount(new BigDecimal("100.00"));
        
        Payment payment2 = createPaymentWithStatus("PAY000002", PaymentStatus.APPROVED);
        payment2.setAmount(new BigDecimal("250.50"));
        
        Payment payment3 = createPaymentWithStatus("PAY000003", PaymentStatus.PENDING);
        payment3.setAmount(new BigDecimal("500.00"));
        
        entityManager.persistAndFlush(payment1);
        entityManager.persistAndFlush(payment2);
        entityManager.persistAndFlush(payment3);

        // When
        BigDecimal total = paymentRepository.calculateTotalApprovedAmount();

        // Then
        assertThat(total).isEqualTo(new BigDecimal("350.50"));
    }

    @Test
    @DisplayName("Debe retornar cero cuando no hay pagos aprobados")
    void debeRetornarCeroCuandoNoHayPagosAprobados() {
        // Given
        Payment payment = createPaymentWithStatus("PAY001", PaymentStatus.PENDING);
        entityManager.persistAndFlush(payment);

        // When
        BigDecimal total = paymentRepository.calculateTotalApprovedAmount();

        // Then
        assertThat(total).isEqualTo(BigDecimal.ZERO);
    }

    @ParameterizedTest
    @DisplayName("Debe verificar existencia de número de referencia correctamente")
    @CsvSource({
        "PAY000001, true",
        "PAY000002, false",
        "INEXISTENTE, false"
    })
    void debeVerificarExistenciaDeNumeroDeReferenciaCorrectamente(String refNumber, boolean shouldExist) {
        // Given
        if (shouldExist) {
            Payment payment = createPayment("PAY000001", "100.00", "test@example.com", LocalDateTime.now());
            entityManager.persistAndFlush(payment);
        }

        // When
        boolean exists = paymentRepository.existsByReferenceNumber(refNumber);

        // Then
        assertThat(exists).isEqualTo(shouldExist);
    }

    @Test
    @DisplayName("Debe manejar restricción de unicidad en número de referencia")
    void debeManejarRestriccionDeUnicidadEnNumeroDeReferencia() {
        // Given
        Payment payment1 = createPayment("PAY000001", "100.00", "test1@example.com", LocalDateTime.now());
        Payment payment2 = createPayment("PAY000001", "200.00", "test2@example.com", LocalDateTime.now());
        
        entityManager.persistAndFlush(payment1);

        // When & Then
        assertThatThrownBy(() -> {
            entityManager.persistAndFlush(payment2);
        }).isInstanceOf(Exception.class);
    }

    // Métodos auxiliares
    private Payment createPayment(String refNumber, String amount, String email, LocalDateTime createdAt) {
        Payment payment = new Payment();
        payment.setReferenceNumber(refNumber);
        payment.setAmount(new BigDecimal(amount));
        payment.setPayerEmail(email);
        payment.setDescription("Pago de prueba");
        payment.setStatus(PaymentStatus.PENDING);
        payment.setCreatedAt(createdAt);
        return payment;
    }

    private Payment createPaymentWithStatus(String refNumber, PaymentStatus status) {
        Payment payment = new Payment();
        payment.setReferenceNumber(refNumber);
        payment.setAmount(new BigDecimal("100.00"));
        payment.setPayerEmail("test@example.com");
        payment.setDescription("Pago de prueba");
        payment.setStatus(status);
        payment.setCreatedAt(LocalDateTime.now());
        return payment;
    }
}