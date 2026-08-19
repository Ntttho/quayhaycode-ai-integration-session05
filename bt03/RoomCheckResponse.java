package com.rhotels.booking.dto;

/**
 * Đóng gói kết quả đầu ra đảm bảo an toàn luồng hội thoại của Spring AI.
 */
public record RoomCheckResponse(
    boolean isSuccess,
    boolean isAvailable,
    double pricePerNight,
    String message
) {}