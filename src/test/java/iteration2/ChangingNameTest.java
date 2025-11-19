package iteration2;

import generators.RandomData;
import io.restassured.RestAssured;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import io.restassured.http.ContentType;
import models.CreateUserRequest;
import models.UpdateProfileRequest;
import models.UpdateProfileResponse;
import models.UserRole;
import org.apache.http.HttpStatus;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import requests.AdminCreateUserRequester;
import requests.UpdateProfileRequester;
import specs.RequestSpecs;
import specs.ResponceSpecs;

import java.util.List;
import java.util.stream.Stream;

import static io.restassured.RestAssured.given;

public class ChangingNameTest extends BaseTest {
    @Test
    public void UserCanChangeNameUsingTwoWordsSeparatedBySpaceTest() {
        //preparing data for creating a user
        CreateUserRequest userRequest = CreateUserRequest.builder()
                .username(RandomData.getUsername())
                .password(RandomData.getPassword())
                .role(UserRole.USER.toString())
                .build();

        //creating user
        new AdminCreateUserRequester(
                RequestSpecs.adminSpec(),
                ResponceSpecs.entityWasCreated())
                .post(userRequest);

        //preparing request for updating profile
        UpdateProfileRequest updateProfileRequest = UpdateProfileRequest.builder()
                .name("Harry Potter")
                .build();

        //sending the request for updating profile
        UpdateProfileResponse updateProfileResponse = new UpdateProfileRequester(
                RequestSpecs.authAsUser(userRequest.getUsername(), userRequest.getPassword()),
                ResponceSpecs.profileWasUpdated())
                .post(updateProfileRequest)
                .extract()
                .as(UpdateProfileResponse.class);

        softly.assertThat(updateProfileRequest.getName()).isEqualTo(updateProfileResponse.getCustomer().getName());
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
       //preparing data for creating a user
        CreateUserRequest userRequest = CreateUserRequest.builder()
                .username(RandomData.getUsername())
                .password(RandomData.getPassword())
                .role(UserRole.USER.toString())
                .build();

        //creating user
        new AdminCreateUserRequester(
                RequestSpecs.adminSpec(),
                ResponceSpecs.entityWasCreated())
                .post(userRequest);

        //preparing request for updating profile
        UpdateProfileRequest updateProfileRequest = UpdateProfileRequest.builder()
                .name(newName)
                .build();

        //sending the request for updating profile
        new UpdateProfileRequester(
                RequestSpecs.authAsUser(userRequest.getUsername(), userRequest.getPassword()),
                ResponceSpecs.requestReturnsBadRequest(errorMessage))
                .post(updateProfileRequest);
    }
}