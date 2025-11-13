package software.project.apartment.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Table(name = "notifications")
@EntityListeners(AuditingEntityListener.class)
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "title", length = 100, nullable = false)
    private String title;

    @Column(name = "content", columnDefinition = "TEXT", nullable = false)
    private String content;

    @Column(name = "sender", length = 100, nullable = false)
    private String sender;

    // @Column(name = "sent_at", nullable = false)
    // private LocalDateTime sentAt;

    @Column(name = "urgent", nullable = false)
    private Boolean urgent = false; // false = normal, true = urgent

    @Column(name = "scope", columnDefinition = "TEXT", nullable = false)
    private String scope;

    // @Column(name = "send_success")
    // private Boolean sendSuccess = false;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
}
