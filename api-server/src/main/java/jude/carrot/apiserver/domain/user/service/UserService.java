package jude.carrot.apiserver.domain.user.service;

import jude.carrot.apiserver.domain.image.ThumbnailImage;
import jude.carrot.apiserver.domain.image.repository.ImageRepository;
import jude.carrot.apiserver.domain.user.Address;
import jude.carrot.apiserver.domain.user.User;
import jude.carrot.apiserver.domain.user.exception.NotAuthorizeException;
import jude.carrot.apiserver.domain.user.exception.UserFoundException;
import jude.carrot.apiserver.domain.user.exception.UserNotFoundException;
import jude.carrot.apiserver.domain.user.repository.UserRepository;
import jude.carrot.apiserver.service.exception.CustomException;
import jude.carrot.apiserver.service.status.Status;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.awt.*;
import java.net.URI;

import static jude.carrot.apiserver.domain.user.dto.UserDto.*;
import static jude.carrot.apiserver.domain.user.dto.UserDto.FetchUserDto.from;
import static jude.carrot.apiserver.domain.user.web.request.UserRequest.*;
import static jude.carrot.apiserver.service.status.Status.*;
import static org.springframework.util.StringUtils.*;

@Service
@Transactional
public class UserService {
    private final UserRepository userRepository;
    private final ImageRepository imageRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    private final RestTemplate restTemplate;
    private final String kakaoToken;
    private final String kakaoUrl;
    private final ObjectMapper mapper;

    public UserService(BCryptPasswordEncoder passwordEncoder, ImageRepository imageRepository, UserRepository userRepository
    , @Value("${jude.kakao-token}") String kakaoToken, @Value("${jude.kakao-url}") String kakaoUrl,ObjectMapper mapper, RestTemplate restTemplate) {
        this.passwordEncoder = passwordEncoder;
        this.imageRepository = imageRepository;
        this.userRepository = userRepository;
        this.restTemplate = restTemplate;
        this.kakaoToken = kakaoToken;
        this.kakaoUrl = kakaoUrl;
        this.mapper = mapper;
    }

    public void signUp(SignUpRequest signUpRequest) {
        String email = signUpRequest.getEmail();
        String password = signUpRequest.getPassword();
        userRepository.findUser(email)
                .ifPresent(user -> {
                    throw new UserFoundException(USER_EXIST);
                });
        String encodePassword = passwordEncoder.encode(password);
        userRepository.save(email,encodePassword);
    }


    public FetchUserDto fetchUser(Long userId, Long requesterId) {
        User fetchUser = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(USER_NOT_EXIST));

        boolean isMine = fetchUser.getId().equals(requesterId);
        return from(fetchUser,isMine);
    }

    public void updateUser(Long userId, Long requesterId, UpdateUserRequest updateUserRequest) {
        User fetchUser = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(USER_NOT_EXIST));
        if(!fetchUser.getId().equals(requesterId)) throw new NotAuthorizeException(UPDATE_USER_NOT_AUTHORIZE);
        String imageUrl = updateUserRequest.getProfileImageUrl();
        ThumbnailImage preImage = fetchUser.getImage();
        saveImage(imageUrl,preImage,fetchUser);
        String rawPassword = updateUserRequest.getPassword();
        String encodedPassword = passwordEncoder.encode(rawPassword);
        updateUserRequest.updateUser(fetchUser,encodedPassword);
    }

    private void saveImage(String imageUrl, ThumbnailImage preImage,User user){
        if(!hasText(imageUrl)) return;
        String preImageUrl = "";
        if(preImage != null){
            preImageUrl = preImage.getUrl();
        }
        if(!imageUrl.equals(preImageUrl)){
            ThumbnailImage newImage = ThumbnailImage.from(imageUrl);
            imageRepository.saveThumbnailImage(newImage);
            user.setImage(newImage);
        }
    }

    public void verifyAddress(VerifyAddressUserRequest verifyAddressUserRequest, Long userId) {
        User fetchUser = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(USER_NOT_EXIST));

        String longitude = verifyAddressUserRequest.getLongitude();
        String latitude = verifyAddressUserRequest.getLatitude();
        if(!isValid(longitude,latitude)) throw new CustomException(Status.NOT_VALID_ADDRESS);
        ResponseEntity<String> responseEntity = fetchResponseEntity(longitude,latitude);

        if(responseEntity.getStatusCode() != HttpStatus.OK) throw new CustomException(Status.EXTERNAL_SERVER_ERROR);

        String response = responseEntity.getBody();
        JsonNode root = mapper.readTree(response);
        String firstRegion = root.at("/documents/0/region_1depth_name").asText();
        String secondRegion = root.at("/documents/0/region_2depth_name").asText();
        String thirdRegion = root.at("/documents/0/region_3depth_name").asText();
        String fourthRegion = root.at("/documents/0/region_4depth_name").asText();
        Address address = Address.from(firstRegion,secondRegion,thirdRegion,fourthRegion);
        fetchUser.setAddress(address);
        fetchUser.setVerified(true);
    }

    private ResponseEntity<String> fetchResponseEntity(String longitude, String latitude) {
        URI uri = UriComponentsBuilder
                .fromUriString(kakaoUrl)
                .queryParam("x", longitude)
                .queryParam("y", latitude)
                .build()
                .toUri();

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "KakaoAK " + kakaoToken);

        return restTemplate.exchange(
                uri,
                HttpMethod.GET,
                new HttpEntity<>(headers),
                String.class
        );
    }

    private boolean isValid(String longitude, String latitude){
        return hasText(longitude) && hasText(latitude);
    }
}
