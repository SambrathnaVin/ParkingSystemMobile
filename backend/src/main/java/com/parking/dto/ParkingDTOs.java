package com.parking.dto;

import com.parking.model.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class ParkingDTOs {

    // ─── Request DTOs ───────────────────────────────────────────────────────────

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class CheckInRequest {
        private String licensePlate;
        private String slotNumber;
        private Vehicle.VehicleType vehicleType;
        private String ownerName;
        private String ownerPhone;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class CheckOutRequest {
        private String ticketNumber;
        private ParkingRecord.PaymentMethod paymentMethod;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class CreateSlotRequest {
        private String slotNumber;
        private ParkingSlot.SlotType slotType;
        private String floor;
        private String zone;
        private Double hourlyRate;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class ReservationRequest {
        private String licensePlate;
        private String slotNumber;
        private LocalDateTime reservedFrom;
        private LocalDateTime reservedUntil;
        private String ownerName;
        private String ownerPhone;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class VehicleRequest {
        private String licensePlate;
        private Vehicle.VehicleType vehicleType;
        private String ownerName;
        private String ownerPhone;
        private String ownerEmail;
        private String vehicleColor;
        private String vehicleModel;
    }

    // ─── Response DTOs ──────────────────────────────────────────────────────────

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class SlotResponse {
        private Long id;
        private String slotNumber;
        private String slotType;
        private String status;
        private String floor;
        private String zone;
        private Double hourlyRate;
        private LocalDateTime updatedAt;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class CheckInResponse {
        private String ticketNumber;
        private String slotNumber;
        private String licensePlate;
        private LocalDateTime entryTime;
        private Double hourlyRate;
        private String message;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class CheckOutResponse {
        private String ticketNumber;
        private String slotNumber;
        private String licensePlate;
        private LocalDateTime entryTime;
        private LocalDateTime exitTime;
        private Long durationMinutes;
        private BigDecimal totalAmount;
        private String paymentStatus;
        private String message;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class DashboardStats {
        private Long totalSlots;
        private Long availableSlots;
        private Long occupiedSlots;
        private Long reservedSlots;
        private Long maintenanceSlots;
        private BigDecimal todayRevenue;
        private Long todayEntries;
        private Long currentlyParked;
        private Double occupancyRate;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class ParkingRecordResponse {
        private Long id;
        private String ticketNumber;
        private String slotNumber;
        private String licensePlate;
        private String ownerName;
        private LocalDateTime entryTime;
        private LocalDateTime exitTime;
        private Long durationMinutes;
        private BigDecimal totalAmount;
        private String paymentStatus;
        private String paymentMethod;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class ReservationResponse {
        private Long id;
        private String confirmationCode;
        private String slotNumber;
        private String licensePlate;
        private LocalDateTime reservedFrom;
        private LocalDateTime reservedUntil;
        private String status;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class ApiResponse<T> {
        private boolean success;
        private String message;
        private T data;

        public static <T> ApiResponse<T> success(T data, String message) {
            return ApiResponse.<T>builder().success(true).message(message).data(data).build();
        }

        public static <T> ApiResponse<T> error(String message) {
            return ApiResponse.<T>builder().success(false).message(message).build();
        }
    }
}
