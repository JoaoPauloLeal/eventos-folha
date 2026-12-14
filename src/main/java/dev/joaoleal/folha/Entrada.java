package dev.joaoleal.folha;

import jakarta.validation.constraints.*;

public record Entrada(
    @NotNull @Pattern(regexp = "[A-Za-z0-9_-]{6,64}") String chave,
    @NotNull @Pattern(regexp = "20[0-9]{2}-(0[1-9]|1[0-2])") String competencia,
    @NotNull @Pattern(regexp = "[A-Za-z0-9-]{1,24}") String matricula,
    @Positive @Max(999999999) long centavos
) {}
