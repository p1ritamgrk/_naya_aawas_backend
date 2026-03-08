package com.room_rental.com.stha.DTO;

import com.room_rental.com.stha.models.enums.Role;
import com.room_rental.com.stha.validation.UniqueEmail;
import com.room_rental.com.stha.validation.UniqueUsername;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.*;
import org.springframework.web.multipart.MultipartFile;

@Getter
@Setter
@RequiredArgsConstructor
public class SignUpRequest {
    @NotBlank(message = "Full name must not be blank")
    private String fullName;

    @NotBlank(message = "Email must not be blank")
    @Email(message = "Invalid email format")
    @UniqueEmail
    private String email;

    @NotBlank(message = "Username must not be blank")
    @UniqueUsername
    private String username;

    @NotBlank(message = "Phone number must not be blank")
    @Pattern(
            regexp = "^(98|97)\\d{8}$",
            message = "Phone number must start with 98 or 97 and be exactly 10 digits"
    )
    private String phoneNumber;

    @NotBlank(message = "Password must not be blank")
    @Pattern(
            regexp = "^(?=.*[A-Z])(?=.*[a-z])(?=.*\\d)(?=.*[@$!%*?&#])[A-Za-z\\d@$!%*?&#]{8,}$",
            message = "Password must be at least 8 characters long, contain at least one uppercase letter, one lowercase letter, one digit, and one special character."
    )
    private String password;

    @NotBlank(message = "Confirm password must not be blank")
    private String confirmPassword;

    @NotBlank(message = "Address must not be blank")
    private String address;

    private MultipartFile idCard;

    @NotNull(message = "Role must not be null")
    private Role role;
}
