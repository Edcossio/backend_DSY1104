package com.figuras.pos.dto.response;

import lombok.*;

import java.time.LocalDateTime;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class ApiResponseDTO<T> {
    private Boolean success;
    private String message;
    private T data;
    @Builder.Default
    private LocalDateTime timestamp = LocalDateTime.now();
    private Integer status;

    public static <T> ApiResponseDTO<T> ok(String message, T data) {
        return ApiResponseDTO.<T>builder()
                .success(true).message(message).data(data).status(200).build();
    }

    public static <T> ApiResponseDTO<T> created(String message, T data) {
        return ApiResponseDTO.<T>builder()
                .success(true).message(message).data(data).status(201).build();
    }

    public static <T> ApiResponseDTO<T> error(String message, Integer status) {
        return ApiResponseDTO.<T>builder()
                .success(false).message(message).status(status).build();
    }
}