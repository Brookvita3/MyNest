package software.project.apartment.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import software.project.apartment.dto.ResponseObject;
import software.project.apartment.dto.auth.LoginRequest;
import software.project.apartment.dto.auth.LoginResponse;
import software.project.apartment.service.auth.AuthService;

@RestController
@RequiredArgsConstructor
@RequestMapping(path = "${app.version}/")
public class AuthController {
    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<ResponseObject> login(@RequestBody LoginRequest request) {
        LoginResponse response = authService.login(request);
        return ResponseEntity.status(HttpStatus.OK).body(ResponseObject.builder()
                .message("Login successful")
                .data(response)
                .build());
    }

    @GetMapping("/ping")
    public ResponseEntity<ResponseObject> check(Authentication authentication) {
        String id = authentication.getName();
        return ResponseEntity.status(HttpStatus.OK).body(ResponseObject.builder()
                .message("ok")
                .data("id: " + id)
                .build());
    }
}
