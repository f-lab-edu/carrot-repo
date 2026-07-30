package jude.carrot.apiserver.domain.post;

import jakarta.persistence.*;
import jude.carrot.apiserver.domain.image.PostImage;
import jude.carrot.apiserver.domain.image.ThumbnailImage;
import jude.carrot.apiserver.domain.user.Address;
import jude.carrot.apiserver.domain.user.User;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Post {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String title;
    private Integer price;
    private Address address;
    @ManyToOne
    private User user;
    @OneToOne
    private ThumbnailImage thumbnailImage;
    @OneToMany(mappedBy = "post")
    private List<PostImage> contentImages = new ArrayList<>();

    @Builder
    private Post(String title, Integer price, Address address, User user, ThumbnailImage thumbnailImage, List<PostImage> contentImages){
        this.title = title;
        this.price = price;
        this.address = address;
        this.user = user;
        this.thumbnailImage = thumbnailImage;
        this.contentImages = contentImages;
    }
}
