package com.room_rental.com.stha.DTO;

import com.room_rental.com.stha.models.enums.Category;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class RoomFilterRequestDto {
    @NotBlank(message = "type is required")
    private String type;
    private String location;
    private Category roomType;
    private Integer minBudget;
    private Integer maxBudget;
}
