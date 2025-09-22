package com.techtrend.microservicio.controller;

import com.techtrend.microservicio.model.Payment;
import com.techtrend.microservicio.model.PaymentStatus;
import com.techtrend.microservicio.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Controlador REST para la gestión de pagos
 * 
 * @author TechTrend Team
 * @version 1.0.0
 */
@RestController
@RequestMapping("/payments")
@Tag(name = "Payment Controller", description = "API para la gestión de pagos")
@CrossOrigin(origins = "*")
public class PaymentController {

    private static final Logger logger = LoggerFactory.getLogger(PaymentController.class);

    private final PaymentService paymentService;

    @Autowired
    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @Operation(summary = "Crear un nuevo pago", description = "Crea un nuevo pago en el sistema")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Pago creado exitosamente",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = Payment.class))),
        @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos"),
        @ApiResponse(responseCode = "409", description = "Número de referencia ya existe")
    })
    @PostMapping
    public ResponseEntity<?> createPayment(@Valid @RequestBody Payment payment) {
        try {
            logger.info("Solicitud para crear pago con referencia: {}", payment.getReferenceNumber());
            Payment createdPayment = paymentService.createPayment(payment);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdPayment);
        } catch (IllegalArgumentException e) {
            logger.error("Error al crear pago: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            logger.error("Error interno al crear pago", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Error interno del servidor"));
        }
    }

    @Operation(summary = "Obtener todos los pagos", description = "Obtiene una lista de todos los pagos")
    @ApiResponse(responseCode = "200", description = "Lista de pagos obtenida exitosamente")
    @GetMapping
    public ResponseEntity<List<Payment>> getAllPayments() {
        logger.info("Solicitud para obtener todos los pagos");
        List<Payment> payments = paymentService.findAllPayments();
        return ResponseEntity.ok(payments);
    }

    @Operation(summary = "Obtener pago por ID", description = "Obtiene un pago específico por su identificador")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Pago encontrado",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = Payment.class))),
        @ApiResponse(responseCode = "404", description = "Pago no encontrado")
    })
    @GetMapping("/{id}")
    public ResponseEntity<?> getPaymentById(
            @Parameter(description = "ID del pago") @PathVariable Long id) {
        logger.info("Solicitud para obtener pago por ID: {}", id);
        Optional<Payment> payment = paymentService.findPaymentById(id);
        
        if (payment.isPresent()) {
            return ResponseEntity.ok(payment.get());
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Pago no encontrado con ID: " + id));
        }
    }

    @Operation(summary = "Obtener pago por número de referencia", 
              description = "Obtiene un pago específico por su número de referencia")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Pago encontrado"),
        @ApiResponse(responseCode = "404", description = "Pago no encontrado")
    })
    @GetMapping("/reference/{referenceNumber}")
    public ResponseEntity<?> getPaymentByReferenceNumber(
            @Parameter(description = "Número de referencia del pago") @PathVariable String referenceNumber) {
        logger.info("Solicitud para obtener pago por referencia: {}", referenceNumber);
        Optional<Payment> payment = paymentService.findPaymentByReferenceNumber(referenceNumber);
        
        if (payment.isPresent()) {
            return ResponseEntity.ok(payment.get());
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Pago no encontrado con referencia: " + referenceNumber));
        }
    }

    @Operation(summary = "Obtener pagos por email del pagador", 
              description = "Obtiene todos los pagos asociados a un email específico")
    @GetMapping("/payer/{payerEmail}")
    public ResponseEntity<List<Payment>> getPaymentsByPayerEmail(
            @Parameter(description = "Email del pagador") @PathVariable String payerEmail) {
        logger.info("Solicitud para obtener pagos por email: {}", payerEmail);
        List<Payment> payments = paymentService.findPaymentsByPayerEmail(payerEmail);
        return ResponseEntity.ok(payments);
    }

    @Operation(summary = "Obtener pagos por estado", 
              description = "Obtiene todos los pagos que tienen un estado específico")
    @GetMapping("/status/{status}")
    public ResponseEntity<List<Payment>> getPaymentsByStatus(
            @Parameter(description = "Estado del pago") @PathVariable PaymentStatus status) {
        logger.info("Solicitud para obtener pagos por estado: {}", status);
        List<Payment> payments = paymentService.findPaymentsByStatus(status);
        return ResponseEntity.ok(payments);
    }

    @Operation(summary = "Procesar un pago", description = "Aprueba o rechaza un pago pendiente")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Pago procesado exitosamente"),
        @ApiResponse(responseCode = "400", description = "El pago no puede ser procesado"),
        @ApiResponse(responseCode = "404", description = "Pago no encontrado")
    })
    @PutMapping("/{id}/process")
    public ResponseEntity<?> processPayment(
            @Parameter(description = "ID del pago") @PathVariable Long id,
            @Parameter(description = "true para aprobar, false para rechazar") 
            @RequestParam boolean approved) {
        try {
            logger.info("Solicitud para procesar pago ID: {}, aprobado: {}", id, approved);
            Payment processedPayment = paymentService.processPayment(id, approved);
            return ResponseEntity.ok(processedPayment);
        } catch (IllegalArgumentException e) {
            logger.error("Error al procesar pago: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @Operation(summary = "Cancelar un pago", description = "Cancela un pago pendiente")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Pago cancelado exitosamente"),
        @ApiResponse(responseCode = "400", description = "El pago no puede ser cancelado"),
        @ApiResponse(responseCode = "404", description = "Pago no encontrado")
    })
    @PutMapping("/{id}/cancel")
    public ResponseEntity<?> cancelPayment(
            @Parameter(description = "ID del pago") @PathVariable Long id) {
        try {
            logger.info("Solicitud para cancelar pago ID: {}", id);
            Payment cancelledPayment = paymentService.cancelPayment(id);
            return ResponseEntity.ok(cancelledPayment);
        } catch (IllegalArgumentException e) {
            logger.error("Error al cancelar pago: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @Operation(summary = "Obtener total de pagos aprobados", 
              description = "Calcula el monto total de todos los pagos aprobados")
    @GetMapping("/total-approved")
    public ResponseEntity<Map<String, BigDecimal>> getTotalApprovedAmount() {
        logger.info("Solicitud para obtener total de pagos aprobados");
        BigDecimal total = paymentService.calculateTotalApprovedAmount();
        return ResponseEntity.ok(Map.of("totalApprovedAmount", total));
    }

    @Operation(summary = "Obtener pagos por rango de fechas", 
              description = "Obtiene pagos creados entre dos fechas específicas")
    @GetMapping("/date-range")
    public ResponseEntity<List<Payment>> getPaymentsBetweenDates(
            @Parameter(description = "Fecha de inicio (formato: yyyy-MM-dd'T'HH:mm:ss)")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @Parameter(description = "Fecha de fin (formato: yyyy-MM-dd'T'HH:mm:ss)")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        logger.info("Solicitud para obtener pagos entre fechas: {} - {}", startDate, endDate);
        List<Payment> payments = paymentService.findPaymentsBetweenDates(startDate, endDate);
        return ResponseEntity.ok(payments);
    }

    @Operation(summary = "Verificar existencia de número de referencia", 
              description = "Verifica si ya existe un pago con el número de referencia especificado")
    @GetMapping("/exists/{referenceNumber}")
    public ResponseEntity<Map<String, Boolean>> checkReferenceNumberExists(
            @Parameter(description = "Número de referencia a verificar") @PathVariable String referenceNumber) {
        logger.info("Verificando existencia de referencia: {}", referenceNumber);
        boolean exists = paymentService.existsByReferenceNumber(referenceNumber);
        return ResponseEntity.ok(Map.of("exists", exists));
    }
}