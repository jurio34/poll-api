package br.com.gtg.pool_app.repository;

import br.com.gtg.pool_app.model.PollModel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface PollRepository extends JpaRepository<PollModel, UUID> {
}
