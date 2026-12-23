package br.com.gtg.pool_app.repository;

import br.com.gtg.pool_app.model.VoteModel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface VoteRepository extends JpaRepository<VoteModel, UUID> {
    boolean existsByPollPollIdAndEmail(UUID pollId, String email);
}
