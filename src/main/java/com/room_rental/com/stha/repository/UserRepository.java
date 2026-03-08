package com.room_rental.com.stha.repository;

import com.room_rental.com.stha.models.MultiImages;
import com.room_rental.com.stha.models.User;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends MongoRepository<User, String> {

    @Query("{ '$or': [ { 'email': ?0 }, { 'username': ?0 } ] }")
    Optional<User> findByUsernameOrEmail(String email);

    boolean existsByUsername(String username);
    boolean existsByEmail(String email);

    @Query("{ '$and': [ {'isActive': true},{'role': 'RENTER'} ] }")
    List<User> getAllActiveRenterUser();

    @Query("{ '$and': [ {'isActive': true},{'role': 'LANDLORD'} ] }")
    List<User> getAllActiveLandLordUser();

    @Query("{ '$and': [ {'isActive': false},{'role': 'RENTER'} ] }")
    List<User> getAllInActiveRenterUser();

    @Query("{ '$and': [ {'isActive': false}, {'role': 'LANDLORD'} ] }")
    List<User> getAllInActiveLandLordUser();

    @Query("{'role': 'RENTER'}")
    List<User> getAllRenterUser();

    @Query("{'role': 'LANDLORD'}")
    List<User> getAllLandLordUser();

}
