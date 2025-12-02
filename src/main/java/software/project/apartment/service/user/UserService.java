package software.project.apartment.service.user;

import java.security.SecureRandom;
import java.time.Instant;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import software.project.apartment.entity.Contract;
import software.project.apartment.entity.User;
import software.project.apartment.enums.Role;
import software.project.apartment.repository.UserRepository;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private static final SecureRandom RANDOM = new SecureRandom();

    @Transactional
    public User createUserFromContract(Contract contract) {
        User user = User.builder()
            .username(contract.getLesseeCitizenId())
            .password(contract.getLesseePhone())
            .citizenId(contract.getLesseeCitizenId())
            .email(contract.getEmail())
            .address(contract.getLesseeAddress())
            .phoneNumber(contract.getLesseePhone())
            .firstName(contract.getLesseeFirstName())
            .lastName(contract.getLesseeLastName())
            .role(Role.RENTER)
            .createdAt(Instant.now())
            .build();

        return userRepository.save(user);
    }
}
