package br.com.gtg.pool_app.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "options")
@Getter
@Setter
public class OptionModel {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID optionsId;
    @Column(length = 50, nullable = false)
    private String label;

    @ManyToOne
    @JoinColumn(name = "poll_id")
    private PollModel poll;

    @OneToMany(mappedBy = "option")
    private Set<VoteModel> voteModels;
}
