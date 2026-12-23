package br.com.gtg.pool_app.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "votes")
@Getter
@Setter
public class VoteModel {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID voteId;
    @ManyToOne
    @JoinColumn(name = "options_id")
    private OptionModel option;

    @Column(length = 254, nullable = false)
    private String email;

    @ManyToOne
    @JoinColumn(name = "poll_id")
    private PollModel poll;
}
