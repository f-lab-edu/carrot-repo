package jude.carrot.apiserver.domain.user.dto;


import com.fasterxml.jackson.annotation.JsonInclude;
import jude.carrot.apiserver.domain.image.ThumbnailImage;
import jude.carrot.apiserver.domain.user.Address;
import jude.carrot.apiserver.domain.user.User;
import lombok.*;
import org.springframework.util.StringUtils;

public class UserDto {
    private UserDto(){}

    @Builder
    @Getter
    public static class FetchUserDto{
        private Long id;
        private String email;
        @JsonInclude(value = JsonInclude.Include.NON_NULL)
        private String password;
        private String nickname;
        @JsonInclude(value = JsonInclude.Include.NON_NULL)
        private String profileImageUrl;
        private Address address;
        private Boolean verified;
        private Boolean isMine;
        public static FetchUserDto from(User user,boolean isMine){

            ThumbnailImage image = user.getImage();

            return FetchUserDto.builder()
                    .id(user.getId())
                    .email(user.getEmail())
                    .password(isMine ? user.getPassword() : null)
                    .nickname(user.getNickname())
                    .profileImageUrl(image == null || !StringUtils.hasText(image.getUrl()) ? null : image.getUrl())
                    .address(user.getAddress())
                    .verified(isMine ? user.isVerified() : null)
                    .isMine(isMine)
                    .build();
        }
    }
}
