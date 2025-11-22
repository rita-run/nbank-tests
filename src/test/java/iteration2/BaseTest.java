package iteration2;

import models.User;
import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import requests.steps.AdminSteps;

public class BaseTest {
    protected SoftAssertions softly;
    protected User user;

    @BeforeEach
    public void setupTest() {
        this.softly = new SoftAssertions();
        user = AdminSteps.createUser();
    }

    @AfterEach
    public void afterTest() {
        softly.assertAll();
        AdminSteps.deleteUser(user);
    }
}