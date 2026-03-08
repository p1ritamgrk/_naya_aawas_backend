package com.room_rental.com.stha.service;

import com.room_rental.com.stha.DTO.RoomResponseDTO;

import java.util.List;

public interface WishlistService {
    List<RoomResponseDTO> getWishlistRoomByUser();

    void toggleWishlistByUser(String roomId);
}
