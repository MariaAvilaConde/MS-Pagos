package com.techtrend.microservicio.service.impl;

import com.techtrend.microservicio.model.Payment;
import com.techtrend.microservicio.model.PaymentStatus;
import com.techtrend.microservicio.repository.PaymentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Pruebas unitarias para PaymentServiceImpl
 * 
 * @author TechTrend Team
 * @version 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("PaymentService - Pruebas Unitarias")
class PaymentServiceImplTest {

    @Mock
    private PaymentRepository paymentRepository;

    @InjectMocks
    private PaymentServiceImpl paymentService;

    private Payment validPayment;

    @BeforeEach
    void setUp() {
        validPayment = new Payment();
        validPayment.setId(1L);
        validPayment.setReferenceNumber("PAY000001");
        validPayment.setAmount(new BigDecimal("100.00"));
        validPayment.setDescription("Pago de prueba");
        validPayment.setPayerEmail("test@example.com");
        validPayment.setStatus(PaymentStatus.PENDING);
        validPayment.setCreatedAt(LocalDateTime.now());
    }

    @ParameterizedTest
    @DisplayName("Debe crear pagos exitosamente con diferentes montos válidos")
    @CsvSource({
        "0.01, PAY000001, test@example.com, Pago mínimo",
        "100.50, PAY000002, user@example.com, Pago normal",
        "999.99, PAY000003, admin@example.com, Pago alto",
        "9999.99, PAY000004, customer@example.com, Pago máximo permitido"
    })
    void debeCrearPagosExitosamenteConDiferentesMontos(String amount, String refNumber, String email, String description) {
        // Given
        Payment payment = new Payment();
        payment.setAmount(new BigDecimal(amount));
        payment.setReferenceNumber(refNumber);
        payment.setPayerEmail(email);
        payment.setDescription(description);

        Payment savedPayment = new Payment();
        savedPayment.setId(1L);
        savedPayment.setAmount(new BigDecimal(amount));
        savedPayment.setReferenceNumber(refNumber);
        savedPayment.setPayerEmail(email);
        savedPayment.setDescription(description);
        savedPayment.setStatus(PaymentStatus.PENDING);
        savedPayment.setCreatedAt(LocalDateTime.now());

        when(paymentRepository.existsByReferenceNumber(refNumber)).thenReturn(false);
        when(paymentRepository.save(any(Payment.class))).thenReturn(savedPayment);

        // When
        Payment result = paymentService.createPayment(payment);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getAmount()).isEqualTo(new BigDecimal(amount));
        assertThat(result.getReferenceNumber()).isEqualTo(refNumber);
        assertThat(result.getPayerEmail()).isEqualTo(email);
        assertThat(result.getDescription()).isEqualTo(description);
        assertThat(result.getStatus()).isEqualTo(PaymentStatus.PENDING);
        
        verify(paymentRepository).existsByReferenceNumber(refNumber);
        verify(paymentRepository).save(any(Payment.class));
    }

    @ParameterizedTest
    @DisplayName("Debe fallar al crear pagos con datos inválidos")
    @MethodSource("provideInvalidPaymentData")
    void debeFallarAlCrearPagosConDatosInvalidos(Payment payment, String expectedErrorMessage) {
        // Given
        when(paymentRepository.existsByReferenceNumber(anyString())).thenReturn(false);

        // When & Then
        assertThatThrownBy(() -> paymentService.createPayment(payment))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining(expectedErrorMessage);
        
        verify(paymentRepository, never()).save(any(Payment.class));
    }

    static Stream<Arguments> provideInvalidPaymentData() {
        return Stream.of(
                Arguments.of(createPaymentWithAmount(null), "El monto debe ser mayor a cero"),
                Arguments.of(createPaymentWithAmount(BigDecimal.ZERO), "El monto debe ser mayor a cero"),
                Arguments.of(createPaymentWithAmount(new BigDecimal("-10")), "El monto debe ser mayor a cero"),
                Arguments.of(createPaymentWithReferenceNumber(null), "El número de referencia es obligatorio"),
                Arguments.of(createPaymentWithReferenceNumber(""), "El número de referencia es obligatorio"),
                Arguments.of(createPaymentWithEmail(null), "El email del pagador es obligatorio"),
                Arguments.of(createPaymentWithEmail(""), "El email del pagador es obligatorio"),
                Arguments.of(createPaymentWithDescription(null), "La descripción es obligatoria"),
                Arguments.of(createPaymentWithDescription(""), "La descripción es obligatoria")
        );
    }

    @ParameterizedTest
    @DisplayName("Debe procesar pagos correctamente según lógica de negocio")
    @CsvSource({
        "100.00, true, APPROVED",
        "500.00, true, APPROVED", 
        "9999.99, true, APPROVED",
        "10000.01, true, REJECTED",
        "15000.00, true, REJECTED",
        "100.00, false, REJECTED",
        "500.00, false, REJECTED"
    })
    void debeProcesarPagosCorrectamenteSegunLogicaDeNegocio(String amount, boolean approved, PaymentStatus expectedStatus) {
        // Given
        Payment payment = new Payment();
        payment.setId(1L);
        payment.setAmount(new BigDecimal(amount));
        payment.setReferenceNumber("PAY000001");
        payment.setPayerEmail("test@example.com");
        payment.setDescription("Pago de prueba");
        payment.setStatus(PaymentStatus.PENDING);

        Payment processedPayment = new Payment();
        processedPayment.setId(1L);
        processedPayment.setAmount(new BigDecimal(amount));
        processedPayment.setReferenceNumber("PAY000001");
        processedPayment.setPayerEmail("test@example.com");
        processedPayment.setDescription("Pago de prueba");
        processedPayment.setStatus(expectedStatus);

        when(paymentRepository.findById(1L)).thenReturn(Optional.of(payment));
        when(paymentRepository.save(any(Payment.class))).thenReturn(processedPayment);

        // When
        Payment result = paymentService.processPayment(1L, approved);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getStatus()).isEqualTo(expectedStatus);
        
        verify(paymentRepository).findById(1L);
        verify(paymentRepository).save(any(Payment.class));
    }

    @ParameterizedTest
    @DisplayName("Debe fallar al procesar pagos con estados no válidos")
    @ValueSource(strings = {"APPROVED", "REJECTED", "CANCELLED"})
    void debeFallarAlProcesarPagosConEstadosNoValidos(PaymentStatus currentStatus) {
        // Given
        Payment payment = new Payment();
        payment.setId(1L);
        payment.setStatus(currentStatus);

        when(paymentRepository.findById(1L)).thenReturn(Optional.of(payment));

        // When & Then
        assertThatThrownBy(() -> paymentService.processPayment(1L, true))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("El pago ya fue procesado");
        
        verify(paymentRepository).findById(1L);
        verify(paymentRepository, never()).save(any(Payment.class));
    }

    @Test
    @DisplayName("Debe buscar pagos por ID exitosamente")
    void debeBuscarPagosPorIdExitosamente() {
        // Given
        when(paymentRepository.findById(1L)).thenReturn(Optional.of(validPayment));

        // When
        Optional<Payment> result = paymentService.findPaymentById(1L);

        // Then
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(validPayment);
        
        verify(paymentRepository).findById(1L);
    }

    @Test
    @DisplayName("Debe retornar Optional vacío cuando pago no existe")
    void debeRetornarOptionalVacioCuandoPagoNoExiste() {
        // Given
        when(paymentRepository.findById(999L)).thenReturn(Optional.empty());

        // When
        Optional<Payment> result = paymentService.findPaymentById(999L);

        // Then
        assertThat(result).isEmpty();
        
        verify(paymentRepository).findById(999L);
    }

    @Test
    @DisplayName("Debe buscar pagos por número de referencia exitosamente")
    void debeBuscarPagosPorNumeroDeReferenciaExitosamente() {
        // Given
        when(paymentRepository.findByReferenceNumber("PAY000001")).thenReturn(Optional.of(validPayment));

        // When
        Optional<Payment> result = paymentService.findPaymentByReferenceNumber("PAY000001");

        // Then
        assertThat(result).isPresent();
        assertThat(result.get().getReferenceNumber()).isEqualTo("PAY000001");
        
        verify(paymentRepository).findByReferenceNumber("PAY000001");
    }

    @Test
    @DisplayName("Debe buscar pagos por email del pagador exitosamente")
    void debeBuscarPagosPorEmailDelPagadorExitosamente() {
        // Given
        List<Payment> payments = Arrays.asList(validPayment);
        when(paymentRepository.findByPayerEmailOrderByCreatedAtDesc("test@example.com"))
                .thenReturn(payments);

        // When
        List<Payment> result = paymentService.findPaymentsByPayerEmail("test@example.com");

        // Then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getPayerEmail()).isEqualTo("test@example.com");
        
        verify(paymentRepository).findByPayerEmailOrderByCreatedAtDesc("test@example.com");
    }

    @Test
    @DisplayName("Debe buscar pagos por estado exitosamente")
    void debeBuscarPagosPorEstadoExitosamente() {
        // Given
        List<Payment> payments = Arrays.asList(validPayment);
        when(paymentRepository.findByStatusOrderByCreatedAtDesc(PaymentStatus.PENDING))
                .thenReturn(payments);

        // When
        List<Payment> result = paymentService.findPaymentsByStatus(PaymentStatus.PENDING);

        // Then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getStatus()).isEqualTo(PaymentStatus.PENDING);
        
        verify(paymentRepository).findByStatusOrderByCreatedAtDesc(PaymentStatus.PENDING);
    }

    @Test
    @DisplayName("Debe cancelar pago pendiente exitosamente")
    void debeCancelarPagoPendienteExitosamente() {
        // Given
        Payment cancelledPayment = new Payment();
        cancelledPayment.setId(1L);
        cancelledPayment.setStatus(PaymentStatus.CANCELLED);

        when(paymentRepository.findById(1L)).thenReturn(Optional.of(validPayment));
        when(paymentRepository.save(any(Payment.class))).thenReturn(cancelledPayment);

        // When
        Payment result = paymentService.cancelPayment(1L);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getStatus()).isEqualTo(PaymentStatus.CANCELLED);
        
        verify(paymentRepository).findById(1L);
        verify(paymentRepository).save(any(Payment.class));
    }

    @Test
    @DisplayName("Debe fallar al cancelar pago que no está pendiente")
    void debeFallarAlCancelarPagoQueNoEstaPendiente() {
        // Given
        Payment approvedPayment = new Payment();
        approvedPayment.setId(1L);
        approvedPayment.setStatus(PaymentStatus.APPROVED);

        when(paymentRepository.findById(1L)).thenReturn(Optional.of(approvedPayment));

        // When & Then
        assertThatThrownBy(() -> paymentService.cancelPayment(1L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Solo se pueden cancelar pagos pendientes");
        
        verify(paymentRepository).findById(1L);
        verify(paymentRepository, never()).save(any(Payment.class));
    }

    @Test
    @DisplayName("Debe calcular total de pagos aprobados correctamente")
    void debeCalcularTotalDePagosAprobadosCorrectamente() {
        // Given
        BigDecimal expectedTotal = new BigDecimal("1500.00");
        when(paymentRepository.calculateTotalApprovedAmount()).thenReturn(expectedTotal);

        // When
        BigDecimal result = paymentService.calculateTotalApprovedAmount();

        // Then
        assertThat(result).isEqualTo(expectedTotal);
        
        verify(paymentRepository).calculateTotalApprovedAmount();
    }

    @Test
    @DisplayName("Debe retornar cero cuando no hay pagos aprobados")
    void debeRetornarCeroCuandoNoHayPagosAprobados() {
        // Given
        when(paymentRepository.calculateTotalApprovedAmount()).thenReturn(null);

        // When
        BigDecimal result = paymentService.calculateTotalApprovedAmount();

        // Then
        assertThat(result).isEqualTo(BigDecimal.ZERO);
        
        verify(paymentRepository).calculateTotalApprovedAmount();
    }

    @Test
    @DisplayName("Debe validar existencia de número de referencia correctamente")
    void debeValidarExistenciaDeNumeroDeReferenciaCorrectamente() {
        // Given
        when(paymentRepository.existsByReferenceNumber("PAY000001")).thenReturn(true);
        when(paymentRepository.existsByReferenceNumber("PAY999")).thenReturn(false);

        // When & Then
        assertThat(paymentService.existsByReferenceNumber("PAY000001")).isTrue();
        assertThat(paymentService.existsByReferenceNumber("PAY999")).isFalse();
        
        verify(paymentRepository).existsByReferenceNumber("PAY000001");
        verify(paymentRepository).existsByReferenceNumber("PAY999");
    }

    @Test
    @DisplayName("Debe fallar al crear pago con número de referencia duplicado")
    void debeFallarAlCrearPagoConNumeroDeReferenciaDuplicado() {
        // Given
        when(paymentRepository.existsByReferenceNumber("PAY000001")).thenReturn(true);

        // When & Then
        assertThatThrownBy(() -> paymentService.createPayment(validPayment))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Ya existe un pago con el número de referencia");
        
        verify(paymentRepository).existsByReferenceNumber("PAY000001");
        verify(paymentRepository, never()).save(any(Payment.class));
    }

    // Métodos auxiliares para crear pagos de prueba
    private static Payment createPaymentWithAmount(BigDecimal amount) {
        Payment payment = new Payment();
        payment.setAmount(amount);
        payment.setReferenceNumber("PAY000001");
        payment.setPayerEmail("test@example.com");
        payment.setDescription("Test payment");
        return payment;
    }

    private static Payment createPaymentWithReferenceNumber(String refNumber) {
        Payment payment = new Payment();
        payment.setAmount(new BigDecimal("100.00"));
        payment.setReferenceNumber(refNumber);
        payment.setPayerEmail("test@example.com");
        payment.setDescription("Test payment");
        return payment;
    }

    private static Payment createPaymentWithEmail(String email) {
        Payment payment = new Payment();
        payment.setAmount(new BigDecimal("100.00"));
        payment.setReferenceNumber("PAY000001");
        payment.setPayerEmail(email);
        payment.setDescription("Test payment");
        return payment;
    }

    private static Payment createPaymentWithDescription(String description) {
        Payment payment = new Payment();
        payment.setAmount(new BigDecimal("100.00"));
        payment.setReferenceNumber("PAY000001");
        payment.setPayerEmail("test@example.com");
        payment.setDescription(description);
        return payment;
    }
}