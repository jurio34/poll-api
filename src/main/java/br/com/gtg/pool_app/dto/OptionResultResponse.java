package br.com.gtg.pool_app.dto;

import java.util.UUID;

public record OptionResultResponse(UUID optionId, String label, Long votes) {
}
