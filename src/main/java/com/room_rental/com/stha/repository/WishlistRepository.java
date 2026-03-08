package com.room_rental.com.stha.repository;

import com.room_rental.com.stha.models.Wishlist;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WishlistRepository extends MongoRepository<Wishlist, String> {

    @Query(value = "{ 'user.$id': ?0 }", exists = true)
    List<Wishlist> getWishlistsByUser(ObjectId userId);
    
    @Query(value = "{ $and: [ { 'user.$id': ?0 }, { 'room.$id': ?1 } ] }", delete = true)
    void deleteWishlistByUserIdAndRoomId(ObjectId userId, ObjectId roomId);

    @Query(value = "{ $and: [ { 'user.$id': ?0 }, { 'room.$id': ?1 } ] }", exists = true)
    boolean existsByUserIdAndRoomId(ObjectId userId, ObjectId roomId);
}
