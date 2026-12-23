package br.com.gtg.pool_app.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record VoteRequest(@NotNull UUID optionId, @Email @Size(max = 254) @NotBlank String email) {
}
