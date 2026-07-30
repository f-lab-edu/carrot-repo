package jude.carrot.apiserver.domain.image;

import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import jude.carrot.apiserver.domain.post.Post;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PostImage extends BaseImage{

    @ManyToOne
    private Post post;

    @Builder
    private PostImage(String url){
        this.url = url;
    }

    public static PostImage from(String url){
        return PostImage.builder()
                .url(url)
                .build();
    }

}
