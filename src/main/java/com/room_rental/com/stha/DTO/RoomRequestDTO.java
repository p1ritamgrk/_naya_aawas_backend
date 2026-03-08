package com.room_rental.com.stha.DTO;

import com.room_rental.com.stha.models.enums.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class RoomRequestDTO {

    @NotNull
    private Purpose purpose;

    @NotNull
    @Size(min = 1, max = 100)
    private String title;

    @NotNull
    private Category category;

    @NotNull
    @Min(0)
    private Integer price;

    private Date createdDate;

    @NotNull
    private Boolean negotiable;
    @NotNull
    private MultipartFile image;

    // Amenities:
    @NotNull
    private LocalDate dateOfBuild;

    @Min(0)
    private Integer bedRoom;

    @NotNull
    private Boolean kitchen;

    @NotNull
    private Boolean bathRoom;
    @NotNull
    private Face face;
    @NotNull
    private Boolean furnishing;
    @NotNull
    private Boolean parking;
    @NotNull
    private Boolean balcony;
    @NotNull
    private Floor floor;
    @NotNull
    private Boolean waterFacility;

    @NotNull
    private RoadType roadType;

    // More Details:
    @NotBlank
    @Pattern(regexp = "^98\\d{8}$", message = "Phone number must start with 98 and be exactly 10 digits")
    private String phoneNumber;

    @NotNull
    @Size(min = 1, max = 200)
    private String location;

    @NotNull
    @Size(max = 100)
    private String description;

    @NotNull
    private List<LocalArea> localArea;

    @NotNull
    @Size(min = 4,message = "add images at least 4")
    private List<MultipartFile> morePhotos;
}
