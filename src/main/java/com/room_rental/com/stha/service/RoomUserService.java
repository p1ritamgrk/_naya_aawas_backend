package com.room_rental.com.stha.service;

import com.room_rental.com.stha.DTO.ChangePasswordDTO;
import com.room_rental.com.stha.DTO.ProfileDTO;
import com.room_rental.com.stha.models.User;

import java.io.IOException;
import java.util.List;

public interface RoomUserService {

    void changePassword(ChangePasswordDTO changePasswordDTO, String id);
    User updateProfile(String id, ProfileDTO profileDTO) throws IOException;

    User getExtractDetails(String username);

    void saveConfirmUser(User user);

    void userStatusToggle(String userId);

    List<User> getAllLandLordUser();
    List<User> getAllRenterUser();

    List<User> getAllActiveRenterUser();
    List<User> getAllActiveLandLordUser();


    List<User> getAllInActiveRenterUser();
    List<User> getAllInActiveLandLordUser();

    void deleteUserById(String userId);
}
