package jude.carrot.apiserver.domain.image.repository;

import jude.carrot.apiserver.domain.image.ThumbnailImage;
import jude.carrot.apiserver.domain.image.repository.jpa.PostImageJpaRepository;
import jude.carrot.apiserver.domain.image.repository.jpa.ThumbnailImageJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class ImageRepositoryImpl implements ImageRepository{
    private final ThumbnailImageJpaRepository thumbnailImageJpaRepository;
    private final PostImageJpaRepository postImageJpaRepository;

    @Override
    public ThumbnailImage saveThumbnailImage(ThumbnailImage image) {
        return thumbnailImageJpaRepository.save(image);
    }
}
