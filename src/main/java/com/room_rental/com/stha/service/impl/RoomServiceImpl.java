package com.room_rental.com.stha.service.impl;

import com.room_rental.com.stha.DTO.RoomFilterRequestDto;
import com.room_rental.com.stha.DTO.RoomRequestDTO;
import com.room_rental.com.stha.DTO.RoomResponseDTO;
import com.room_rental.com.stha.exception.RoomRentalException;
import com.room_rental.com.stha.models.MultiImages;
import com.room_rental.com.stha.models.Room;
import com.room_rental.com.stha.models.User;
import com.room_rental.com.stha.models.enums.RoomStatus;
import com.room_rental.com.stha.repository.MultiImageRepo;
import com.room_rental.com.stha.repository.RoomRepository;
import com.room_rental.com.stha.repository.WishlistRepository;
import com.room_rental.com.stha.service.RoomService;
import com.room_rental.com.stha.util.ImageUtil;
import io.swagger.v3.oas.models.security.SecurityScheme;
import lombok.RequiredArgsConstructor;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import java.io.IOException;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RoomServiceImpl implements RoomService {

   private final RoomRepository roomRepository;
    private final MultiImageRepo multiImageRepo;
    private final MongoTemplate mongoTemplate;
    private final ImageUtil imageUtil;
    private final WishlistRepository wishlistRepository;

    @Override
    public void createRoom(RoomRequestDTO roomRequestDTO, User user) throws IOException {
        Room room = Room.builder()
                .purpose(roomRequestDTO.getPurpose())
                .title(roomRequestDTO.getTitle())
                .description(roomRequestDTO.getDescription())
                .createdDate(new Date(System.currentTimeMillis()))
                .category(roomRequestDTO.getCategory())
                .price(roomRequestDTO.getPrice())
                .negotiable(roomRequestDTO.getNegotiable())
                .dateOfBuild(roomRequestDTO.getDateOfBuild())
                .bedRoom(roomRequestDTO.getBedRoom())
                .furnishing(roomRequestDTO.getFurnishing())
                .kitchen(roomRequestDTO.getKitchen())
                .bathRoom(roomRequestDTO.getBathRoom())
                .face(roomRequestDTO.getFace())
                .parking(roomRequestDTO.getParking())
                .balcony(roomRequestDTO.getBalcony())
                .floor(roomRequestDTO.getFloor())
                .roadType(roomRequestDTO.getRoadType())
                .waterFacility(roomRequestDTO.getWaterFacility())
                .phoneNumber(roomRequestDTO.getPhoneNumber())
                .location(roomRequestDTO.getLocation())
                .localArea(roomRequestDTO.getLocalArea())
                .roomStatus(RoomStatus.PENDING)
                .isHot(false)
                .isFeature(false)
                .user(user)
                .build();

        if (Objects.nonNull(roomRequestDTO.getImage())) {
            String url = imageUtil.saveImageCloud(roomRequestDTO.getImage(),"Naya_Aawas/Room_Pictures");
            room.setImageFileUrl(url);
        }
        roomRepository.save(room);

        if (Objects.nonNull(roomRequestDTO.getMorePhotos())) {
            roomRequestDTO.getMorePhotos().forEach(value -> {
                String url = imageUtil.saveImageCloud(value,"Naya_Aawas/Room_Pictures/More_Pictures");
                MultiImages multiImages = new MultiImages();
                multiImages.setImageFileUrl(url);
                multiImages.setRoom(room);
                multiImageRepo.save(multiImages);
            });
        }
    }


    @Override
    public void deleteRoom(String roomId) {
        roomRepository.deleteById(roomId);
    }

    @Override
    public Room updateRoom(RoomRequestDTO roomRequestDTO) {
        return null;
    }

    @Override
    public RoomResponseDTO getRoomById(String  roomId) {
        Room room = roomRepository.getByRoomId(roomId).orElseThrow(()->new RoomRentalException("Room not Found!"));
        List<MultiImages> multiImagesList = multiImageRepo.findByRoomId(new ObjectId(room.getId()).toHexString());
        List<String> multiImages = new ArrayList<>();
        multiImagesList.forEach(img->{
            multiImages.add(img.getImageFileUrl());
        });
//        multiImages.add(room.getImageFileUrl());
        return RoomResponseDTO.builder()
                .room(room)
                .morePhotos(multiImages)
                .build();
    }

    @Override
    public List<RoomResponseDTO> getTotalRoom(String type) {

        if(Objects.equals(type,"total")){
            List<Room> results = roomRepository.findAll();
            return convertRoomToRoomResponseDto(results);
        } else if (Objects.equals(type,"approved")) {
            Query query = new Query();
            query.addCriteria(Criteria.where("roomStatus").is(RoomStatus.APPROVED.toString()));
            List<Room> results = mongoTemplate.find(query, Room.class);
            return convertRoomToRoomResponseDto(results);
        } else if (Objects.equals(type,"rejected")) {
            Query query = new Query();
            query.addCriteria(Criteria.where("roomStatus").is(RoomStatus.REJECTED.toString()));
            List<Room> results = mongoTemplate.find(query, Room.class);
            return convertRoomToRoomResponseDto(results);

        }else if (Objects.equals(type,"pending")) {
            Query query = new Query();
            query.addCriteria(Criteria.where("roomStatus").is(RoomStatus.PENDING.toString()));
            List<Room> results = mongoTemplate.find(query, Room.class);
            return convertRoomToRoomResponseDto(results);
        }else {
            throw new RoomRentalException("Invalid type");
        }
    }

    @Override
    public List<RoomResponseDTO> getAllRoom(RoomFilterRequestDto requestDto) {

        Query query = new Query();
        List<Room> roomList = new ArrayList<>();
        query= validateRoomFilter(query,requestDto);
        if(requestDto.getType().equalsIgnoreCase("total")){
            query.addCriteria(Criteria.where("roomStatus").is(RoomStatus.APPROVED.toString()));
            roomList = mongoTemplate.find(query, Room.class);
        } else if (requestDto.getType().equalsIgnoreCase("feature")) {
            query.addCriteria(Criteria.where("roomStatus").is(RoomStatus.APPROVED.toString()));
            query.addCriteria(Criteria.where("isFeature").is(true));
            roomList = mongoTemplate.find(query, Room.class);
        } else if (requestDto.getType().equalsIgnoreCase("hot")) {
            query.addCriteria(Criteria.where("roomStatus").is(RoomStatus.APPROVED.toString()));
            query.addCriteria(Criteria.where("isHot").is(true));
            roomList = mongoTemplate.find(query, Room.class);
        }else {
            throw new RoomRentalException("Invalid type");
        }

        List<RoomResponseDTO> roomResponseDTOList = new ArrayList<>();

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated() || authentication instanceof AnonymousAuthenticationToken) {
            roomList.forEach(room -> {
                List<MultiImages> multiImagesList = multiImageRepo.findByRoomId(new ObjectId(room.getId()).toHexString());
                List<String> multiImages = new ArrayList<>();
                multiImagesList.forEach(img -> {
                    multiImages.add(img.getImageFileUrl());
                });
                RoomResponseDTO roomResponseDTO = RoomResponseDTO.builder()
                        .room(room)
                        .morePhotos(multiImages)
                        .isWishlist(false)
                        .build();
                roomResponseDTOList.add(roomResponseDTO);
            });
            return roomResponseDTOList;

        }else {
            User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

            roomList.forEach(room -> {
                List<MultiImages> multiImagesList = multiImageRepo.findByRoomId(new ObjectId(room.getId()).toHexString());
                boolean wishlist = wishlistRepository.existsByUserIdAndRoomId(new ObjectId(user.getId()),new ObjectId(room.getId()));
                List<String> multiImages = new ArrayList<>();
                multiImagesList.forEach(img -> {
                    multiImages.add(img.getImageFileUrl());
                });
                RoomResponseDTO roomResponseDTO = RoomResponseDTO.builder()
                        .room(room)
                        .morePhotos(multiImages)
                        .isWishlist(wishlist)
                        .build();
                roomResponseDTOList.add(roomResponseDTO);
            });
            return roomResponseDTOList;
        }
    }

    @Override
    public List<RoomResponseDTO> getAllRoom() {
        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        List<Room> roomList = roomRepository.getAllRoom(new ObjectId(user.getId()));

        List<RoomResponseDTO> roomResponseDTOList = new ArrayList<>();
        roomList.forEach(room -> {
            List<MultiImages> multiImagesList = multiImageRepo.findByRoomId(new ObjectId(room.getId()).toHexString());
            List<String> multiImages = new ArrayList<>();
            multiImagesList.forEach(img -> {
                multiImages.add(img.getImageFileUrl());
            });
            RoomResponseDTO roomResponseDTO = RoomResponseDTO.builder()
                    .room(room)
                    .morePhotos(multiImages)
                    .isWishlist(false)
                    .build();
            roomResponseDTOList.add(roomResponseDTO);
        });
        return roomResponseDTOList;
    }

    public List<RoomResponseDTO> convertRoomToRoomResponseDto(List<Room> rooms) {
       return rooms.stream()
                .map(room -> {
                    RoomResponseDTO roomResponseDTO = new RoomResponseDTO();
                    roomResponseDTO.setRoom(room);
                    List<MultiImages> multiImagesList = multiImageRepo.findByRoomId(new ObjectId(room.getId()).toHexString());
                    List<String> multiImageDetailsList = new ArrayList<>();
                    multiImagesList.forEach(img->{
                        multiImageDetailsList.add(img.getImageFileUrl());
                    });
                    roomResponseDTO.setMorePhotos(multiImageDetailsList);
                    return roomResponseDTO;
                })
                .collect(Collectors.toList());
    }

    public Query validateRoomFilter(Query query , RoomFilterRequestDto requestDto) {

        Integer minBudget  = requestDto.getMinBudget();
        Integer maxBudget = requestDto.getMaxBudget();

//        if(Objects.nonNull(requestDto.getBudget())) {
//            String[] budget = requestDto.getBudget().split("-");
//            fromBudget = Integer.valueOf(budget[0]);
//            toBudget = Integer.valueOf(budget[1]);
//        }

        if(Objects.nonNull(requestDto.getLocation())) {
            String input = requestDto.getLocation().toLowerCase().trim();
            String[] words = input.split("\\s+");

            StringBuilder regexPattern = new StringBuilder();
            for (String word : words) {
                if (!regexPattern.isEmpty()) regexPattern.append(".*");
                regexPattern.append(Pattern.quote(word));
            }
            query.addCriteria(Criteria.where("location").regex(regexPattern.toString(), "i"));
        }
        if(Objects.nonNull(requestDto.getRoomType()))
            query.addCriteria(Criteria.where("category").is(requestDto.getRoomType()));
        if(Objects.isNull(requestDto.getMaxBudget()) && Objects.nonNull(requestDto.getMinBudget()))
            query.addCriteria(Criteria.where("price").gte(requestDto.getMinBudget()));
        if(Objects.isNull(requestDto.getMinBudget()) && Objects.nonNull(requestDto.getMaxBudget()))
            query.addCriteria(Criteria.where("price").gte(requestDto.getMaxBudget()));
        if (Objects.nonNull(requestDto.getMinBudget()) && Objects.nonNull(requestDto.getMaxBudget())){
            Criteria priceCriteria = Criteria.where("price");
                priceCriteria = priceCriteria.gte(minBudget);
                priceCriteria = priceCriteria.lte(maxBudget);
            query.addCriteria(priceCriteria);
        }
        return query;
    }
}