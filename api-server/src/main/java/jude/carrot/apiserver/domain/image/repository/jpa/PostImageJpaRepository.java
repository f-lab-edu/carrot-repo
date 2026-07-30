package jude.carrot.apiserver.domain.image.repository.jpa;

import jude.carrot.apiserver.domain.image.BaseImage;
import jude.carrot.apiserver.domain.image.PostImage;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PostImageJpaRepository extends JpaRepository<PostImage,Long> {
}
