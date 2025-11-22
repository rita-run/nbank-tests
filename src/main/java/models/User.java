package models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;

@Data
@AllArgsConstructor
@Getter
public class User {
    private CreateUserRequest request;
    private CreateUserResponse response;
}