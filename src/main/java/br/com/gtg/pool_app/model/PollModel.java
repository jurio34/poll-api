package br.com.gtg.pool_app.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "polls")
@Getter
@Setter
@Data
public class PollModel {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID pollId;
    @Column(length = 100, nullable = false)
    private String question;

    @CreationTimestamp
    @Column(updatable = false, insertable = false)
    private LocalDateTime createdAt;
    @Column(nullable = false)
    private LocalDateTime closesAt;

    @OneToMany(mappedBy = "poll", cascade = CascadeType.PERSIST)
    private List<OptionModel> options;

    @OneToMany(mappedBy = "poll")
    private Set<VoteModel> voteModels;
}
