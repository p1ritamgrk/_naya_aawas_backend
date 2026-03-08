package com.room_rental.com.stha.controller;

import com.room_rental.com.stha.DTO.*;
import com.room_rental.com.stha.models.User;
import com.room_rental.com.stha.service.AuthenticationService;
import com.room_rental.com.stha.service.JwtService;
import com.room_rental.com.stha.service.RoomUserService;
import jakarta.mail.MessagingException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.Objects;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationService authenticationService;
    private final JwtService jwtService;
    private final RoomUserService roomUserService;


    @PostMapping("/signUp")
    public ResponseEntity<?> signUp(@ModelAttribute @Valid SignUpRequest signUpRequest) throws MessagingException, IOException {
        authenticationService.signUp(signUpRequest);
        return ResponseEntity.ok("User registered successfully");
    }

    @GetMapping("/confirm")
    public ResponseEntity<String> confirmRegistration(@RequestParam("token") String token) {
        token = token.startsWith("Bearer ") ? token.substring(7) : token;

        String userEmail = jwtService.extractUsername(token);
        if(Objects.nonNull(userEmail)) {
            User user = roomUserService.getExtractDetails(userEmail);
            user.setActive(true);
            roomUserService.saveConfirmUser(user);
            return ResponseEntity.ok("Registration confirmed! Your account is now active.");
        } else {
            return ResponseEntity.badRequest().body("Invalid or expired token.");
        }
    }

    @PostMapping("/signIn")
    public ResponseEntity<JwtAuthenticationResponse> signIn(@RequestBody SignInRequest signInRequest) {
        return ResponseEntity.ok(authenticationService.signIn(signInRequest));
    }
    @PostMapping("/signIn/admin")
    public ResponseEntity<JwtAuthenticationResponse> signInAdmin(@RequestBody SignInRequest signInRequest) {
        return ResponseEntity.ok(authenticationService.signInAdmin(signInRequest));
    }

    @PostMapping("/refresh")
    public ResponseEntity<JwtAuthenticationResponse> refresh(@RequestBody RefreshTokenRequest refreshTokenRequest){
        return ResponseEntity.ok(authenticationService.refreshToken(refreshTokenRequest));
    }

    @PostMapping("/reset/password")
    public ResponseEntity<?>  resetPassword(@RequestParam("email") String email) throws MessagingException {
        authenticationService.resetPassword(email);
        return ResponseEntity.ok("Reset password successfully");
    }

    @PostMapping("/update/password")
    public ResponseEntity<?>  updatePassword(@RequestBody @Valid ResetPasswordDTO resetPasswordDTO , @RequestParam("token") String token) throws MessagingException {
        token = token.startsWith("Bearer ") ? token.substring(7) : token;

        String userEmail = jwtService.extractUsername(token);
        if(Objects.nonNull(userEmail)) {
            authenticationService.updatePassword(resetPasswordDTO,userEmail);
        }
        return ResponseEntity.ok("password update successfully");
    }

}