package com.room_rental.com.stha.service;

import com.room_rental.com.stha.DTO.RoomFilterRequestDto;
import com.room_rental.com.stha.DTO.RoomRequestDTO;
import com.room_rental.com.stha.DTO.RoomResponseDTO;
import com.room_rental.com.stha.models.Room;
import com.room_rental.com.stha.models.User;
import org.springframework.core.io.Resource;

import java.io.IOException;
import java.util.List;

public interface RoomService {
    void createRoom(RoomRequestDTO room, User user) throws IOException;

    void deleteRoom(String roomId);

    Room updateRoom(RoomRequestDTO roomRequestDTO);

    RoomResponseDTO getRoomById(String roomId);

    List<RoomResponseDTO> getTotalRoom(String type);

    List<RoomResponseDTO> getAllRoom(RoomFilterRequestDto requestDto);
    List<RoomResponseDTO> getAllRoom();

}
