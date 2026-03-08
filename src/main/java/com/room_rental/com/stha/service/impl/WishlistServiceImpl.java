package com.room_rental.com.stha.service.impl;

import com.room_rental.com.stha.DTO.RoomResponseDTO;
import com.room_rental.com.stha.exception.RoomRentalException;
import com.room_rental.com.stha.models.Room;
import com.room_rental.com.stha.models.User;
import com.room_rental.com.stha.models.Wishlist;
import com.room_rental.com.stha.repository.RoomRepository;
import com.room_rental.com.stha.repository.WishlistRepository;
import com.room_rental.com.stha.service.WishlistService;
import lombok.RequiredArgsConstructor;
import org.bson.types.ObjectId;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class WishlistServiceImpl implements WishlistService {
    private final WishlistRepository wishlistRepository;
    private final RoomRepository roomRepository;
    private final RoomServiceImpl roomServiceImpl;

    @Override
    public List<RoomResponseDTO> getWishlistRoomByUser() {
        User user = (User)SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        List<Wishlist> wishlistList = wishlistRepository.getWishlistsByUser(new ObjectId(user.getId()));
        List<Room> roomList = new ArrayList<>();
        wishlistList.forEach(wishlist -> {
            roomList.add(wishlist.getRoom());
        });
        return roomServiceImpl.convertRoomToRoomResponseDto(roomList);
    }

    @Override
    public void toggleWishlistByUser(String roomId) {
        User user = (User)SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        Room room =roomRepository.findById(roomId).orElseThrow(() -> new RoomRentalException("Room not found"));
        boolean wishlistExists = wishlistRepository.existsByUserIdAndRoomId(new ObjectId(user.getId()) , new ObjectId(room.getId()));
        if(wishlistExists) {
            wishlistRepository.deleteWishlistByUserIdAndRoomId(new ObjectId(user.getId()) , new ObjectId(room.getId()));
        }else {
            Wishlist wishlist = Wishlist.builder()
                    .user(user)
                    .room(room)
                    .build();
            wishlistRepository.save(wishlist);
        }
    }
}
