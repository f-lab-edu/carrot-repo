package jude.carrot.apiserver.domain.image;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ThumbnailImage extends BaseImage{

    @Builder
    private ThumbnailImage(String url){
        this.url = url;
    }

    public static ThumbnailImage from(String url){
        return ThumbnailImage.builder()
                .url(url)
                .build();
    }
}
