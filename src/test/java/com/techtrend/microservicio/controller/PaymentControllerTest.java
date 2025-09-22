package com.techtrend.microservicio.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.techtrend.microservicio.model.Payment;
import com.techtrend.microservicio.model.PaymentStatus;
import com.techtrend.microservicio.service.PaymentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Pruebas unitarias para PaymentController
 */
@WebMvcTest(PaymentController.class)
@DisplayName("PaymentController - Pruebas Unitarias")
class PaymentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PaymentService paymentService;

    @Autowired
    private ObjectMapper objectMapper;

    private Payment validPayment;

    @BeforeEach
    void setUp() {
        validPayment = new Payment();
        validPayment.setId(1L);
        validPayment.setReferenceNumber("PAY001");
        validPayment.setAmount(new BigDecimal("100.00"));
        validPayment.setDescription("Pago de prueba");
        validPayment.setPayerEmail("test@example.com");
        validPayment.setStatus(PaymentStatus.PENDING);
        validPayment.setCreatedAt(LocalDateTime.now());
    }

    // ===============================
    // Crear pagos
    // ===============================

    @ParameterizedTest
    @DisplayName("Debe crear pagos exitosamente con diferentes datos válidos")
    @CsvSource({
        "0.01, PAY1001, test@example.com, Pago mínimo",
        "100.50, PAY1002, user@example.com, Pago normal", 
        "999.99, PAY1003, admin@example.com, Pago alto",
        "9999.99, PAY1004, customer@example.com, Pago máximo"
    })
    void debeCrearPagosExitosamenteConDiferentesDatos(String amount, String refNumber, String email, String description) throws Exception {
        Payment payment = new Payment();
        payment.setAmount(new BigDecimal(amount));
        payment.setReferenceNumber(refNumber);
        payment.setPayerEmail(email);
        payment.setDescription(description);

        Payment createdPayment = new Payment();
        createdPayment.setId(1L);
        createdPayment.setAmount(new BigDecimal(amount));
        createdPayment.setReferenceNumber(refNumber);
        createdPayment.setPayerEmail(email);
        createdPayment.setDescription(description);
        createdPayment.setStatus(PaymentStatus.PENDING);
        createdPayment.setCreatedAt(LocalDateTime.now());

        when(paymentService.createPayment(any(Payment.class))).thenReturn(createdPayment);

        mockMvc.perform(post("/payments")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(payment)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.amount").value(Double.parseDouble(amount)))
                .andExpect(jsonPath("$.referenceNumber").value(refNumber))
                .andExpect(jsonPath("$.payerEmail").value(email))
                .andExpect(jsonPath("$.description").value(description))
                .andExpect(jsonPath("$.status").value("PENDING"));

        verify(paymentService).createPayment(any(Payment.class));
    }

    @ParameterizedTest
    @DisplayName("Debe fallar al crear pagos con datos inválidos")
    @MethodSource("provideInvalidPaymentRequests")
    void debeFallarAlCrearPagosConDatosInvalidos(String paymentJson, String expectedError) throws Exception {
        when(paymentService.createPayment(any(Payment.class)))
                .thenThrow(new IllegalArgumentException(expectedError));

        mockMvc.perform(post("/payments")
                .contentType(MediaType.APPLICATION_JSON)
                .content(paymentJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value(containsString(expectedError)));

        verify(paymentService).createPayment(any(Payment.class));
    }

    static Stream<Arguments> provideInvalidPaymentRequests() {
        return Stream.of(
                Arguments.of("{\"amount\":0,\"referenceNumber\":\"PAY001\",\"payerEmail\":\"test@example.com\",\"description\":\"Test\"}", 
                           "El monto debe ser mayor a cero"),
                Arguments.of("{\"amount\":100,\"referenceNumber\":\"\",\"payerEmail\":\"test@example.com\",\"description\":\"Test\"}", 
                           "El número de referencia es obligatorio"),
                Arguments.of("{\"amount\":100,\"referenceNumber\":\"PAY001\",\"payerEmail\":\"\",\"description\":\"Test\"}", 
                           "El email del pagador es obligatorio"),
                Arguments.of("{\"amount\":100,\"referenceNumber\":\"PAY001\",\"payerEmail\":\"test@example.com\",\"description\":\"\"}", 
                           "La descripción es obligatoria")
        );
    }

    // ===============================
    // Obtener pagos
    // ===============================

    @Test
    @DisplayName("Debe obtener todos los pagos exitosamente")
    void debeObtenerTodosLosPagosExitosamente() throws Exception {
        List<Payment> payments = Arrays.asList(validPayment);
        when(paymentService.findAllPayments()).thenReturn(payments);

        mockMvc.perform(get("/payments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(1L))
                .andExpect(jsonPath("$[0].referenceNumber").value("PAY001"));

        verify(paymentService).findAllPayments();
    }

    @Test
    @DisplayName("Debe obtener pago por ID exitosamente")
    void debeObtenerPagoPorIdExitosamente() throws Exception {
        when(paymentService.findPaymentById(1L)).thenReturn(Optional.of(validPayment));

        mockMvc.perform(get("/payments/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.referenceNumber").value("PAY001"))
                .andExpect(jsonPath("$.amount").value(100.00));

        verify(paymentService).findPaymentById(1L);
    }

    @Test
    @DisplayName("Debe retornar 404 cuando pago por ID no existe")
    void debeRetornar404CuandoPagoPorIdNoExiste() throws Exception {
        when(paymentService.findPaymentById(999L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/payments/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value(containsString("Pago no encontrado con ID: 999")));

        verify(paymentService).findPaymentById(999L);
    }

    @Test
    @DisplayName("Debe obtener pago por número de referencia exitosamente")
    void debeObtenerPagoPorNumeroDeReferenciaExitosamente() throws Exception {
        when(paymentService.findPaymentByReferenceNumber("PAY001")).thenReturn(Optional.of(validPayment));

        mockMvc.perform(get("/payments/reference/PAY001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.referenceNumber").value("PAY001"))
                .andExpect(jsonPath("$.amount").value(100.00));

        verify(paymentService).findPaymentByReferenceNumber("PAY001");
    }

    @Test
    @DisplayName("Debe retornar 404 cuando número de referencia no existe")
    void debeRetornar404CuandoNumeroReferenciaNoExiste() throws Exception {
        when(paymentService.findPaymentByReferenceNumber("INVALID")).thenReturn(Optional.empty());

        mockMvc.perform(get("/payments/reference/INVALID"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value(containsString("Pago no encontrado con referencia: INVALID")));

        verify(paymentService).findPaymentByReferenceNumber("INVALID");
    }

    // ===============================
    // Actualizar y cancelar pagos
    // ===============================

    @Test
    @DisplayName("Debe actualizar estado de pago exitosamente")
    void debeActualizarEstadoPagoExitosamente() throws Exception {
        Payment updatedPayment = new Payment();
        updatedPayment.setId(1L);
        updatedPayment.setReferenceNumber("PAY001");
        updatedPayment.setAmount(validPayment.getAmount());
        updatedPayment.setDescription(validPayment.getDescription());
        updatedPayment.setPayerEmail(validPayment.getPayerEmail());
        updatedPayment.setStatus(PaymentStatus.APPROVED);

        when(paymentService.processPayment(anyLong(), anyBoolean()))
                .thenReturn(updatedPayment);

        mockMvc.perform(put("/payments/1/process")
                .param("approved", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"));

        verify(paymentService).processPayment(1L, true);
    }

    @Test
    @DisplayName("Debe cancelar pago exitosamente")
    void debeCancelarPagoExitosamente() throws Exception {
        Payment cancelledPayment = new Payment();
        cancelledPayment.setId(1L);
        cancelledPayment.setReferenceNumber("PAY001");
        cancelledPayment.setAmount(validPayment.getAmount());
        cancelledPayment.setDescription(validPayment.getDescription());
        cancelledPayment.setPayerEmail(validPayment.getPayerEmail());
        cancelledPayment.setStatus(PaymentStatus.CANCELLED);

        when(paymentService.cancelPayment(1L)).thenReturn(cancelledPayment);

        mockMvc.perform(put("/payments/1/cancel"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));

        verify(paymentService).cancelPayment(1L);
    }

    // ===============================
    // Totales
    // ===============================

    @Test
    @DisplayName("Debe obtener total de pagos aprobados exitosamente")
    void debeObtenerTotalPagosAprobadosExitosamente() throws Exception {
        when(paymentService.calculateTotalApprovedAmount()).thenReturn(new BigDecimal("500.00"));

        mockMvc.perform(get("/payments/total-approved"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalApprovedAmount").value(500.00));

        verify(paymentService).calculateTotalApprovedAmount();
    }
}
