package com.room_rental.com.stha.repository;

import com.room_rental.com.stha.models.Room;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RoomRepository extends MongoRepository<Room, String> {

    @Query("{ '_id' : ?0, 'roomStatus' : 'APPROVED' }")
    Optional<Room> getByRoomId(String roomId);

    @Query("{'roomStatus' : 'APPROVED'}")
    List<Room> getTotalRoom();

    @Query("{ $and: [{'roomStatus' : 'APPROVED' },{'isFeature': true}]}")
    List<Room> getFeatureRoom();

    @Query("{ $and: [{'roomStatus' : 'APPROVED' },{'isHot' : true}]}")
    List<Room> getHotRoom();

    @Query("{'user.$id': ?0}" )
    List<Room> getAllRoom(ObjectId userId);
}
