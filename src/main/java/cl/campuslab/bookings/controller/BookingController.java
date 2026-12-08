package cl.campuslab.bookings.controller;

import cl.campuslab.bookings.dto.BookingRequest;
import cl.campuslab.bookings.dto.BookingResponse;
import cl.campuslab.bookings.enums.BookingStatus;
import cl.campuslab.bookings.service.BookingReportService;
import cl.campuslab.bookings.service.BookingService;

import jakarta.validation.Valid;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;
    private final BookingReportService bookingReportService;

    public BookingController(
            BookingService bookingService,
            BookingReportService bookingReportService
    ) {
        this.bookingService = bookingService;
        this.bookingReportService = bookingReportService;
    }

    @GetMapping
    public ResponseEntity<List<BookingResponse>> findAll(
            @AuthenticationPrincipal Jwt jwt
    ) {
        return ResponseEntity.ok(
                bookingService.findAll(jwt)
        );
    }

    @GetMapping(
            value = "/report.xlsx",
            produces = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
    )
    public ResponseEntity<byte[]> report(
            @RequestParam(required = false) String userId,
            @RequestParam(required = false) Long resourceId
    ) {
        byte[] archivo = bookingReportService.generarReporte(
                userId,
                resourceId
        );

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"reservas-campuslab.xlsx\""
                )
                .contentType(MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
                ))
                .contentLength(archivo.length)
                .body(archivo);
    }

    @GetMapping("/{id}")
    public ResponseEntity<BookingResponse> findById(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt
    ) {
        return ResponseEntity.ok(
                bookingService.findById(id, jwt)
        );
    }

    @PostMapping
    public ResponseEntity<BookingResponse> create(
            @Valid @RequestBody BookingRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(
                        bookingService.create(request, jwt)
                );
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<BookingResponse> changeStatus(
            @PathVariable Long id,
            @RequestParam BookingStatus status,
            @AuthenticationPrincipal Jwt jwt
    ) {
        return ResponseEntity.ok(
                bookingService.changeStatus(
                        id,
                        status,
                        jwt
                )
        );
    }

    @PostMapping("/{id}/stock/reconcile")
    public ResponseEntity<BookingResponse> reconcileStock(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt
    ) {
        return ResponseEntity.ok(
                bookingService.reconcileStock(id, jwt)
        );
    }

    @PostMapping("/{id}/arrival")
    public ResponseEntity<BookingResponse> confirmArrival(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt
    ) {
        return ResponseEntity.ok(
                bookingService.confirmArrival(id, jwt)
        );
    }
}