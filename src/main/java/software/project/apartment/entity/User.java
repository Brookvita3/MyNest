package software.project.apartment.entity;

import jakarta.persistence.*;
import lombok.*;
import software.project.apartment.enums.Role;
import software.project.apartment.enums.Sex;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "users")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private String username;
    private String password;
    private String citizenId;
    private String email;

    @Enumerated(EnumType.STRING)
    private Role role;
    @Enumerated(EnumType.STRING)
    private Sex sex;

    private String phoneNumber;
    private String firstName;
    private String lastName;

    private Instant createdAt;
}
