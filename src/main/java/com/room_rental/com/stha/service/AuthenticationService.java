package com.room_rental.com.stha.service;


import com.room_rental.com.stha.DTO.*;
import jakarta.mail.MessagingException;
import jakarta.validation.Valid;

import java.io.IOException;


public interface AuthenticationService {
    void signUp(SignUpRequest signUpRequest) throws MessagingException, IOException;
    JwtAuthenticationResponse signIn(SignInRequest signInRequest);
    JwtAuthenticationResponse refreshToken(RefreshTokenRequest refreshTokenRequest);

    void resetPassword(String email) throws MessagingException;

    void updatePassword(@Valid ResetPasswordDTO resetPasswordDTO ,String userEmail);

    JwtAuthenticationResponse signInAdmin(SignInRequest signInRequest);
}
