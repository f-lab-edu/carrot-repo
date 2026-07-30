package jude.carrot.apiserver.domain.image.repository;

import jude.carrot.apiserver.domain.image.ThumbnailImage;

public interface ImageRepository {
    ThumbnailImage saveThumbnailImage(ThumbnailImage image);
}
