package com.kipasushi.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class OrderRequestDto {

    @NotBlank(message = "Имя обязательно")
    @Size(min = 2, max = 100, message = "Имя должно быть от 2 до 100 символов")
    private String clientName;

    @NotBlank(message = "Телефон обязателен")
    @Pattern(regexp = "^[+0-9()\\-\\s]{5,20}$", message = "Некорректный номер телефона")
    private String clientPhone;

    @Size(max = 500, message = "Адрес слишком длинный")
    private String deliveryAddress;   // не @NotBlank, т.к. при самовывозе может быть пустым

    @NotBlank(message = "Способ получения обязателен")
    @Pattern(regexp = "DELIVERY|PICKUP", message = "Способ получения: DELIVERY или PICKUP")
    private String deliveryType;

    @Size(max = 1000, message = "Комментарий слишком длинный")
    private String comment;
}