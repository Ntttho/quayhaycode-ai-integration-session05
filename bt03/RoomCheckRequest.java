package com.rhotels.booking.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;

/**
 * Đóng gói tham số đầu vào phòng ngừa LLM ảo tưởng và hỗ trợ Spring AI tạo JSON Schema chặt chẽ.
 */
public record RoomCheckRequest(
    @JsonPropertyDescription("Ngày nhận phòng, bắt buộc định dạng YYYY-MM-DD (Ví dụ: 2026-07-15)")
    @JsonProperty(required = true)
    String checkIn,

    @JsonPropertyDescription("Ngày trả phòng, bắt buộc định dạng YYYY-MM-DD (Ví dụ: 2026-07-20)")
    @JsonProperty(required = true)
    String checkOut,

    @JsonPropertyDescription("Loại phòng khách sạn muốn đặt (Ví dụ: Deluxe, Standard, Suite)")
    @JsonProperty(required = true)
    String roomType
) {}