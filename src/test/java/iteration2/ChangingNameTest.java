package iteration2;

import models.UpdateProfileResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import requests.steps.UserSteps;
import specs.ResponseSpecs;

import java.util.stream.Stream;

public class ChangingNameTest extends BaseTest {
    @Test
    public void UserCanChangeNameUsingTwoWordsSeparatedBySpaceTest() {
        String newName = "Harry Potter";
        UpdateProfileResponse updateProfile = UserSteps.updateProfile(user, newName,
                ResponseSpecs.profileWasUpdated(), UpdateProfileResponse.class);
        softly.assertThat(updateProfile.getCustomer().getName()).isEqualTo(newName);
    }

    private static Stream<Arguments> changingNameInvalidData() {
        return Stream.of(
                Arguments.of("", "Name must contain two words with letters only"),
                Arguments.of("Harry James Potter", "Name must contain two words with letters only"),
                Arguments.of("Harry  Potter", "Name must contain two words with letters only"),
                Arguments.of("Harry  123", "Name must contain two words with letters only")
        );
    }

    @MethodSource("changingNameInvalidData")
    @ParameterizedTest
    public void UserCanNotChangeWithInvalidDataTest(String newName, String errorMessage) {
        UserSteps.updateProfile(user, newName,
                ResponseSpecs.requestReturnsBadRequest(errorMessage),
                null);
    }
}