package com.parking.controller;

import com.parking.dto.ParkingDTOs.*;
import com.parking.service.ParkingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/parking")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ParkingController {

    private final ParkingService parkingService;

    // ─── Dashboard ─────────────────────────────────────────────────────────────

    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<DashboardStats>> getDashboard() {
        return ResponseEntity.ok(ApiResponse.success(parkingService.getDashboardStats(), "Dashboard data retrieved"));
    }

    // ─── Slots ─────────────────────────────────────────────────────────────────

    @GetMapping("/slots")
    public ResponseEntity<ApiResponse<List<SlotResponse>>> getAllSlots() {
        return ResponseEntity.ok(ApiResponse.success(parkingService.getAllSlots(), "Slots retrieved"));
    }

    @GetMapping("/slots/available")
    public ResponseEntity<ApiResponse<List<SlotResponse>>> getAvailableSlots() {
        return ResponseEntity.ok(ApiResponse.success(parkingService.getAvailableSlots(), "Available slots retrieved"));
    }

    @PostMapping("/slots")
    public ResponseEntity<ApiResponse<SlotResponse>> createSlot(@RequestBody CreateSlotRequest request) {
        try {
            return ResponseEntity
                    .ok(ApiResponse.success(parkingService.createSlot(request), "Slot created successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PatchMapping("/slots/{id}/status")
    public ResponseEntity<ApiResponse<SlotResponse>> updateSlotStatus(
            @PathVariable Long id,
            @RequestParam String status) {
        return ResponseEntity
                .ok(ApiResponse.success(parkingService.updateSlotStatus(id, status), "Slot status updated"));
    }

    // ─── Check-In / Check-Out ─────────────────────────────────────────────────

    @PostMapping("/check-in")
    public ResponseEntity<ApiResponse<CheckInResponse>> checkIn(@RequestBody CheckInRequest request) {
        try {
            return ResponseEntity.ok(ApiResponse.success(parkingService.checkIn(request), "Check-in successful"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/check-out")
    public ResponseEntity<ApiResponse<CheckOutResponse>> checkOut(@RequestBody CheckOutRequest request) {
        try {
            return ResponseEntity.ok(ApiResponse.success(parkingService.checkOut(request), "Check-out successful"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    // ─── Records ──────────────────────────────────────────────────────────────

    @GetMapping("/records")
    public ResponseEntity<ApiResponse<List<ParkingRecordResponse>>> getAllRecords() {
        return ResponseEntity.ok(ApiResponse.success(parkingService.getAllRecords(), "Records retrieved"));
    }

    @GetMapping("/records/active")
    public ResponseEntity<ApiResponse<List<ParkingRecordResponse>>> getActiveRecords() {
        return ResponseEntity.ok(ApiResponse.success(parkingService.getActiveRecords(), "Active records retrieved"));
    }

    @GetMapping("/records/ticket/{ticketNumber}")
    public ResponseEntity<ApiResponse<ParkingRecordResponse>> getRecordByTicket(@PathVariable String ticketNumber) {
        try {
            return ResponseEntity
                    .ok(ApiResponse.success(parkingService.getRecordByTicket(ticketNumber), "Record retrieved"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    // ─── Reservations ─────────────────────────────────────────────────────────

    @PostMapping("/reservations")
    public ResponseEntity<ApiResponse<ReservationResponse>> createReservation(@RequestBody ReservationRequest request) {
        try {
            return ResponseEntity
                    .ok(ApiResponse.success(parkingService.createReservation(request), "Reservation created"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @DeleteMapping("/reservations/{code}")
    public ResponseEntity<ApiResponse<Void>> cancelReservation(@PathVariable String code) {
        try {
            parkingService.cancelReservation(code);
            return ResponseEntity.ok(ApiResponse.success(null, "Reservation cancelled"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
}
