package br.com.gtg.pool_app.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.List;

public record PollRequest(@NotBlank @Size(max = 100) String question, @NotNull @Future LocalDateTime closesAt, @NotNull List<@NotBlank @Size(max = 50) String> options) {
}
