package com.room_rental.com.stha.DTO;

import lombok.*;

/**

*   @author pritam shrestha
*   @version v1.0
*   @date 2025-01-16

**/

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ImageDto {
    private String fileName;
    private String filePath;
}