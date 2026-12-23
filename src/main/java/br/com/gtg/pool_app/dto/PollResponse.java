package br.com.gtg.pool_app.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record PollResponse(UUID pollId, String question, LocalDateTime createdAt, LocalDateTime closesAt, List<OptionResponse> options) {
}
