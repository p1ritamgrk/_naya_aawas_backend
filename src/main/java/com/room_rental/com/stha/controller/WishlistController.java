package com.room_rental.com.stha.controller;

import com.room_rental.com.stha.service.WishlistService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * @author pritam shrestha
 * @version v1.0
 * @date 2024-11-09
 **/

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/wishlist")
public class WishlistController {

    private final WishlistService wishlistService;

    @PostMapping("/{roomId}")
    public ResponseEntity<?> toggleWishlistByUser(@PathVariable String roomId) {
        wishlistService.toggleWishlistByUser(roomId);
        return ResponseEntity.ok("Wishlist toggle successfully");
    }
    @GetMapping("/all")
    public ResponseEntity<?> getWishlistRoomByUser() {
        return ResponseEntity.ok(wishlistService.getWishlistRoomByUser());
    }

}
