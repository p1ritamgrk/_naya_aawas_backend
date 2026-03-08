package com.room_rental.com.stha.service.impl;

import com.room_rental.com.stha.DTO.ChangePasswordDTO;
import com.room_rental.com.stha.DTO.ProfileDTO;
import com.room_rental.com.stha.exception.PasswordMismatchException;
import com.room_rental.com.stha.exception.RoomRentalException;
import com.room_rental.com.stha.models.User;
import com.room_rental.com.stha.repository.UserRepository;
import com.room_rental.com.stha.service.RoomUserService;
import com.room_rental.com.stha.util.ImageUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Objects;
import java.util.UUID;


@RequiredArgsConstructor
@Service
public class RoomUserServiceImpl implements RoomUserService {


    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final ImageUtil imageUtil;

    public User updateProfile(String id, ProfileDTO profileDTO) throws IOException {
        User user= userRepository.findById(id).orElseThrow(()->new UsernameNotFoundException("User not found"));
        user.setAddress(profileDTO.getAddress());
        user.setPhoneNumber(profileDTO.getPhoneNumber());

        if(Objects.nonNull(profileDTO.getImage())){
            String url = imageUtil.saveImageCloud(profileDTO.getImage(),"Naya_Aawas/Profile_Pictures");
            user.setImagePath(url);
        }
        userRepository.save(user);
        return user;
    }

    @Override
    public User getExtractDetails(String username) {
        return userRepository.findByUsernameOrEmail(username).orElseThrow(()->new UsernameNotFoundException("User not found"));
    }

    @Override
    public void saveConfirmUser(User user) {
        userRepository.save(user);
    }

    @Override
    public void userStatusToggle(String userId) {
        User user = userRepository.findById(userId).orElseThrow(()->new RoomRentalException("User not found"));
        user.setActive(!user.isActive());
        userRepository.save(user);
    }

    @Override
    public List<User> getAllRenterUser() {
        return userRepository.getAllRenterUser();
    }
    @Override
    public List<User> getAllLandLordUser() {
        return userRepository.getAllLandLordUser();
    }

    @Override
    public List<User> getAllActiveRenterUser() {
       return userRepository.getAllActiveRenterUser();
    }
    @Override
    public List<User> getAllActiveLandLordUser() {
        return userRepository.getAllActiveLandLordUser();
    }

    @Override
    public List<User> getAllInActiveRenterUser() {
        return userRepository.getAllInActiveRenterUser();
    }
    @Override
    public List<User> getAllInActiveLandLordUser() {
        return userRepository.getAllInActiveLandLordUser();
    }

    @Override
    public void deleteUserById(String userId) {
        User user = userRepository.findById(userId).orElseThrow(()->new RoomRentalException("User not found"));
        userRepository.delete(user);
    }


    @Override
    public void changePassword(ChangePasswordDTO changePasswordDTO, String id) {

        User user= userRepository.findById(id).orElseThrow(() -> new UsernameNotFoundException("User not found"));
        if(passwordEncoder.matches(changePasswordDTO.getCurrentPassword(), user.getPassword())){

            if (!changePasswordDTO.getNewPassword().equals(changePasswordDTO.getConfirmPassword())) {
                throw new RoomRentalException("New password and confirm password do not match");
            }
            if(Objects.equals(changePasswordDTO.getCurrentPassword(), changePasswordDTO.getNewPassword())){
                throw new RoomRentalException("Current password and New password should not be the same");
            }
            user.setPassword(passwordEncoder.encode(changePasswordDTO.getNewPassword()));
            userRepository.save(user);
        }else
            throw new PasswordMismatchException("current password do not match");
    }

}
