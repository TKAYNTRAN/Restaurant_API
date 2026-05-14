package com.tkayn.restaurant.dto;

import lombok.Getter;

@Getter
public enum ErrorCode {
    // Reservation errors
    TABLE_CAPACITY_EXCEEDED("RES_001", "Số lượng khách vượt quá sức chứa bàn"),
    TABLE_NOT_AVAILABLE("RES_002", "Bàn không khả dụng trong khung giờ này"),
    RESERVATION_TIME_CONFLICT("RES_003", "Đã có đơn đặt bàn khác trong khoảng thời gian này"),
    INVALID_RESERVATION_TIME("RES_004", "Thời gian đặt bàn không hợp lệ"),

    // Preorder errors
    PREORDER_NOT_ALLOWED("PRE_001", "Chưa đủ điều kiện để đặt món trước"),
    INVALID_PREORDER_STATUS("PRE_002", "Trạng thái preorder không hợp lệ"),

    // Review errors
    REVIEW_NOT_ALLOWED("REV_001", "Chưa đủ điều kiện để đánh giá"),
    REVIEW_ALREADY_EXISTS("REV_002", "Đơn đặt bàn này đã có đánh giá"),

    // Authentication errors
    UNAUTHORIZED("AUTH_001", "Chưa đăng nhập"),
    FORBIDDEN("AUTH_002", "Không có quyền truy cập"),

    // Resource errors
    RESOURCE_NOT_FOUND("RNF_001", "Không tìm thấy tài nguyên"),
    RESOURCE_ALREADY_EXISTS("RNF_002", "Tài nguyên đã tồn tại");

    private final String code;
    private final String message;

    ErrorCode(String code, String message) {
        this.code = code;
        this.message = message;
    }
}
