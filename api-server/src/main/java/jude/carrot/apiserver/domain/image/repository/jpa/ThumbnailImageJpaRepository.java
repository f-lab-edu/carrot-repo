package jude.carrot.apiserver.domain.image.repository.jpa;

import jude.carrot.apiserver.domain.image.ThumbnailImage;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ThumbnailImageJpaRepository extends JpaRepository<ThumbnailImage,Long> {
}
