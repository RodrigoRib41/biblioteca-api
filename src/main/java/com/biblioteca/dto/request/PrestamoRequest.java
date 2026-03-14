package com.biblioteca.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class PrestamoRequest {

    @NotNull @Positive
    private Long libroId;

    @NotNull @Positive
    private Long usuarioId;
}
