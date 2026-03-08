package com.room_rental.com.stha.models;

import com.room_rental.com.stha.models.enums.*;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Document(collection = "room_details")
public class Room {
    @Id
    private String id;
    private Purpose purpose;
    private String title;
    private Category category;
    private Integer price;
    private Date createdDate;
    private Boolean negotiable;
    private String imageFileUrl;

    // Amenities:
    private LocalDate dateOfBuild;
    private Integer bedRoom;
    private Boolean kitchen;
    private Boolean bathRoom;
    private Boolean furnishing;
    private Face face;
    private Boolean parking;
    private Boolean balcony;
    private Floor floor;
    private Boolean waterFacility;
    private RoadType roadType;

    // More Details:
    private String phoneNumber;
    private String location;
    private String description;
    private List<LocalArea> localArea;

    private RoomStatus roomStatus;

    // for feature room
    private boolean isFeature;
    private boolean isHot;

    @DBRef
    private User user;

}