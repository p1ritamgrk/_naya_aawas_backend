package com.room_rental.com.stha.controller;

import com.room_rental.com.stha.DTO.ChangePasswordDTO;
import com.room_rental.com.stha.DTO.ProfileDTO;
import com.room_rental.com.stha.models.User;
import com.room_rental.com.stha.service.JwtService;
import com.room_rental.com.stha.service.RoomUserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class RoomUserController {
    private final RoomUserService roomUserService;
    private final JwtService jwtService;


    @GetMapping("/extract-details")
    public ResponseEntity<?> extractDetailsFromToken(@RequestHeader("Authorization") String token) {
        token = token.startsWith("Bearer ") ? token.substring(7) : token;

        String username = jwtService.extractUsername(token);
        User user= roomUserService.getExtractDetails(username);

        Map<String, Object> response = new HashMap<>();
        response.put("User Details", user);
        return ResponseEntity.ok(response);
    }


    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<User> updateProfile(@PathVariable String id, @ModelAttribute @Valid ProfileDTO profileDTO) throws IOException {
         User user= roomUserService.updateProfile(id,profileDTO);
        return  ResponseEntity.ok(user);
    }


    @PostMapping("/{id}")
    public ResponseEntity<?> changePassword(@RequestBody @Valid ChangePasswordDTO changePasswordDTO, @PathVariable String id){
        roomUserService.changePassword(changePasswordDTO,id);
        return ResponseEntity.ok("Password changed successfully");
    }

    @PostMapping("/admin/status")
    public ResponseEntity<?> userStatusToggle(@RequestParam("userId") String userId){
        roomUserService.userStatusToggle(userId);
        return ResponseEntity.ok("Successfully changed status of user " + userId);
    }

    @GetMapping("/admin/renter/all")
    public ResponseEntity<?> getAllRenterUser(){
        return ResponseEntity.ok(roomUserService.getAllRenterUser());
    }

    @GetMapping("/admin/landlord/all")
    public ResponseEntity<?> getAllLandLordUser(){
        return ResponseEntity.ok(roomUserService.getAllLandLordUser());
    }

    @GetMapping("/admin/renter/active")
    public ResponseEntity<?> getAllActiveRenterUser(){
        return ResponseEntity.ok(roomUserService.getAllActiveRenterUser());
    }

    @GetMapping("/admin/landlord/active")
    public ResponseEntity<?> getAllActiveLandLordUser(){
        return ResponseEntity.ok(roomUserService.getAllActiveLandLordUser());
    }


    @GetMapping("/admin/renter/rejected")
    public ResponseEntity<?> getAllInActiveRenterUser(){
        return ResponseEntity.ok(roomUserService.getAllInActiveRenterUser());
    }

    @GetMapping("/admin/landlord/rejected")
    public ResponseEntity<?> getAllInActiveLandLordUser(){
        return ResponseEntity.ok(roomUserService.getAllInActiveLandLordUser());
    }


    @DeleteMapping()
    public ResponseEntity<?> deleteUserById(@RequestParam("userId") String userId){
        roomUserService.deleteUserById(userId);
        return ResponseEntity.ok("User deleted successfully");
    }

}
