package br.com.gtg.pool_app.repository;

import br.com.gtg.pool_app.dto.OptionResultResponse;
import br.com.gtg.pool_app.model.OptionModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface OptionRepository extends JpaRepository<OptionModel, UUID> {
    @Query("""
        SELECT new br.com.gtg.pool_app.dto.OptionResultResponse(
            o.optionsId,
            o.label,
            COUNT(v.voteId)
        )
        FROM OptionModel o
        LEFT JOIN VoteModel v ON v.option = o
        WHERE o.poll.pollId = :pollId
        GROUP BY o.optionsId, o.label
        """)
    List<OptionResultResponse> findResultsByPollId(@Param("pollId") UUID pollId);
}
