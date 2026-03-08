package com.room_rental.com.stha.service.impl;

import com.room_rental.com.stha.DTO.*;
import com.room_rental.com.stha.exception.RoomRentalException;
import com.room_rental.com.stha.models.enums.Role;
import com.room_rental.com.stha.models.User;
import com.room_rental.com.stha.repository.UserRepository;
import com.room_rental.com.stha.service.AuthenticationService;
import com.room_rental.com.stha.service.JwtService;
import com.room_rental.com.stha.service.RoomUserService;
import com.room_rental.com.stha.util.ImageUtil;
import jakarta.mail.MessagingException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.Objects;
import java.util.UUID;

@RequiredArgsConstructor
@Service
public class AuthenticationServiceImpl implements AuthenticationService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final EmailService emailService;
    private final RoomUserService roomUserService;
    private final ImageUtil imageUtil;



    @Override
    public void signUp(SignUpRequest signUpRequest) throws MessagingException, IOException {

        // Find the user in the database
        boolean exit = userRepository.existsByEmail(signUpRequest.getEmail());
        if (exit) {
            throw new RoomRentalException("Email already in use");
        }

        User user = User.builder()
            .fullName(signUpRequest.getFullName())
            .email(signUpRequest.getEmail())
            .username(signUpRequest.getUsername())
            .profileName(signUpRequest.getUsername())
            .password(passwordEncoder.encode(signUpRequest.getPassword()))
            .phoneNumber(signUpRequest.getPhoneNumber())
            .address(signUpRequest.getAddress())
            .isActive(false)
            .isGoogle(false)
            .build();
        if(signUpRequest.getRole().equals(Role.RENTER)) {
            user.setRole(Role.RENTER);
        } else if (signUpRequest.getRole().equals(Role.LANDLORD)) {
            user.setRole(Role.LANDLORD);
            user.setIdCardPath(imageUtil.saveImageCloud(signUpRequest.getIdCard(),"Naya_Aawas/Profile_Pictures/Id_Card_Picture"));
        } else if (signUpRequest.getRole().equals(Role.AGENT)) {
            user.setRole(Role.LANDLORD);
            user.setIdCardPath(imageUtil.saveImageCloud(signUpRequest.getIdCard(),"Naya_Aawas/Profile_Pictures/Id_Card_Picture"));
        }else {
            throw new RoomRentalException("Invalid role");
        }
        user.setImagePath("https://res.cloudinary.com/dr58xxxot/image/upload/v1739010961/Naya_Aawas/Profile_Pictures/ovqnvdfz3sbseni0ull7.jpg");
        userRepository.save(user);
        var jwt = jwtService.generateToken(user.getEmail());
        emailService.sendConfirmLinkToEmail(signUpRequest.getEmail(), jwt);
    }

    @Override
    public JwtAuthenticationResponse signIn(SignInRequest signInRequest) {
        try {
            // Authenticate the user
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(signInRequest.getUsername(), signInRequest.getPassword())
            );

            // Find the user in the database
            User user = userRepository.findByUsernameOrEmail(signInRequest.getUsername())
                    .orElseThrow(() -> new UsernameNotFoundException("User not found"));

            if(user.getRole().equals(Role.ADMIN)) {
                throw new RoomRentalException("You are admin, So you can't login Here");
            }

            if (user.isActive()) {
                // Generate JWT and refresh token
                var jwt = jwtService.generateToken(signInRequest.getUsername());
                var refreshToken = jwtService.generateRefreshToken(new HashMap<>(), user);

                // Create response with tokens
                JwtAuthenticationResponse jwtAuthenticationResponse = new JwtAuthenticationResponse();
                jwtAuthenticationResponse.setToken(jwt);
                jwtAuthenticationResponse.setRefreshToken((String)refreshToken);
                jwtAuthenticationResponse.setRole(user.getRole().toString());
                return jwtAuthenticationResponse;
            } else {
                // If the user is not verified
                throw new RoomRentalException("User not verified");
            }
        } catch (AuthenticationException ex) {
            throw new RoomRentalException("Invalid username or password");
        }
    }

    @Override
    public JwtAuthenticationResponse signInAdmin(SignInRequest signInRequest) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(signInRequest.getUsername(), signInRequest.getPassword())
            );
            User user = userRepository.findByUsernameOrEmail(signInRequest.getUsername())
                    .orElseThrow(() -> new UsernameNotFoundException("User not found"));

            if(!user.isActive()){
                throw new RoomRentalException("User not verified");
            }

            if(user.getRole().equals(Role.ADMIN)) {

                var jwt = jwtService.generateToken(signInRequest.getUsername());
                var refreshToken = jwtService.generateRefreshToken(new HashMap<>(), user);

                // Create response with tokens
                JwtAuthenticationResponse jwtAuthenticationResponse = new JwtAuthenticationResponse();
                jwtAuthenticationResponse.setToken(jwt);
                jwtAuthenticationResponse.setRefreshToken((String)refreshToken);
                return jwtAuthenticationResponse;
            }else {
                throw new RoomRentalException("You are not Admin, So you can't login Here");
            }

        } catch (AuthenticationException ex) {
            throw new RoomRentalException("Invalid username or password");
        }
    }


    @Override
    public JwtAuthenticationResponse refreshToken(RefreshTokenRequest refreshTokenRequest) {
        String userEmail= jwtService.extractUsername(refreshTokenRequest.getToken());
        User user = userRepository.findByUsernameOrEmail(userEmail).orElseThrow(() -> new UsernameNotFoundException("User not found"));

        if(jwtService.isValidToken(refreshTokenRequest.getToken(),user)){
            var jwt = jwtService.generateToken(user.getEmail());
            JwtAuthenticationResponse jwtAuthenticationResponse= new JwtAuthenticationResponse();
            jwtAuthenticationResponse.setToken(jwt);
            jwtAuthenticationResponse.setRefreshToken(refreshTokenRequest.getToken());
            return jwtAuthenticationResponse;
        }
        return null;
    }

    @Override
    public void resetPassword(String email) throws MessagingException {
    User user = userRepository.findByUsernameOrEmail(email).orElseThrow(() -> new UsernameNotFoundException("User not found"));
    if(Objects.isNull(user)){
        throw new RoomRentalException("User not found");
    }
    var jwt = jwtService.generateToken(user.getEmail());
    emailService.sendResetLinkToEmail(email, jwt);
    }

    @Override
    public void updatePassword(ResetPasswordDTO resetPasswordDTO, String userEmail) {
        User user = roomUserService.getExtractDetails(userEmail);
        if(Objects.equals(resetPasswordDTO.getNewPassword(), resetPasswordDTO.getConfirmPassword())) {
            user.setPassword(passwordEncoder.encode(resetPasswordDTO.getNewPassword()));
            userRepository.save(user);
        }else {
            throw new RoomRentalException("Password does not match");
        }

    }

    public void processOAuthPostLogin(OAuth2AuthenticationToken authenticationToken) throws IOException {
        OAuth2User oauth2User = authenticationToken.getPrincipal();
        String email = oauth2User.getAttribute("email");
        String name = oauth2User.getAttribute("name");
        String pictureUrl = oauth2User.getAttribute("picture");
        String firstName = name.split(" ")[0];

        User user = userRepository.findByUsernameOrEmail(email)
                .orElseGet(() -> {
                    User newUser = new User();
                    newUser.setEmail(email);
                    newUser.setFullName(name);
                    newUser.setProfileName(firstName);
                    newUser.setActive(true);
                    newUser.setRole(Role.RENTER);
                    newUser.setGoogle(true);
                    return newUser;
                });
        user.setProfileName(firstName);
        if (pictureUrl != null) {
            user.setImagePath(pictureUrl);
        }

        userRepository.save(user);
    }
}
