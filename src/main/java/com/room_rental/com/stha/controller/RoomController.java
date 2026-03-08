package com.room_rental.com.stha.controller;

import com.room_rental.com.stha.DTO.RoomFilterRequestDto;
import com.room_rental.com.stha.DTO.RoomRequestDTO;
import com.room_rental.com.stha.models.User;
import com.room_rental.com.stha.service.JwtService;
import com.room_rental.com.stha.service.RoomService;
import com.room_rental.com.stha.service.RoomUserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;


@RestController
@RequiredArgsConstructor
@RequestMapping("/api/room")
public class RoomController {

    private final RoomService roomService;
    private final JwtService jwtService;
    private final RoomUserService roomUserService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> saveRoom(@RequestHeader("Authorization") String token, @ModelAttribute @Valid RoomRequestDTO roomRequestDTO) throws IOException {
        token = token.startsWith("Bearer ") ? token.substring(7) : token;

        String username = jwtService.extractUsername(token);
        User user= roomUserService.getExtractDetails(username);
        roomService.createRoom(roomRequestDTO,user);
        return ResponseEntity.ok("Successfully created a new room");
    }
    @GetMapping("/id")
    public ResponseEntity<?> getRoomById(@RequestParam(value = "roomId") String roomId){
        return ResponseEntity.ok(roomService.getRoomById(roomId));
    }
    @DeleteMapping("/{roomId}")
    public ResponseEntity<?> deleteRoomById(@PathVariable String roomId){
        roomService.deleteRoom(roomId);
        return ResponseEntity.ok("Deleted room");
    }

    @PostMapping("/all")
    public ResponseEntity<?> getAllRoom( @RequestBody @Valid RoomFilterRequestDto requestDto){
        return ResponseEntity.ok(roomService.getAllRoom(requestDto));
    }

    @GetMapping("/admin")
    public ResponseEntity<?> getRoomByAdmin(@RequestParam(value = "type") String type){
        return ResponseEntity.ok(roomService.getTotalRoom(type));
    }

    @GetMapping("/owner")
    public ResponseEntity<?> getAllRoom(){
        return new ResponseEntity<>(roomService.getAllRoom(), HttpStatus.OK);
    }

}
