package jude.carrot.apiserver.domain.user;

import jakarta.persistence.Embeddable;
import lombok.*;

@Embeddable
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode
public class Address {

    private String firstRegion;
    private String secondRegion;
    private String thirdRegion;
    private String fourthRegion;

    @Builder
    private Address(String firstRegion, String secondRegion, String thirdRegion, String fourthRegion) {
        this.firstRegion = firstRegion;
        this.secondRegion = secondRegion;
        this.thirdRegion = thirdRegion;
        this.fourthRegion = fourthRegion;
    }

    public static Address from(String firstRegion, String secondRegion, String thirdRegion, String fourthRegion){
        return Address.builder()
                .firstRegion(firstRegion)
                .secondRegion(secondRegion)
                .thirdRegion(thirdRegion)
                .fourthRegion(fourthRegion)
                .build();
    }
}
