package generators;

import org.apache.commons.lang3.RandomStringUtils;

import java.util.Random;

public class RandomData {
    private static final Random RANDOM = new Random();
    private RandomData() {}

    public static String getUsername() {
        return RandomStringUtils.randomAlphabetic(10);
    }

    public static String getName() {
        String firstName = RandomStringUtils.randomAlphabetic(3, 8);
        String lastName = RandomStringUtils.randomAlphabetic(3, 8);
        return firstName + " " + lastName;
    }

    public static String getPassword() {
        return RandomStringUtils.randomAlphabetic(3).toUpperCase() +
        RandomStringUtils.randomAlphabetic(5).toLowerCase() +
                RandomStringUtils.randomNumeric(3) + "%$#";
    }

    public static double getValidDepositAmount() {

        double min = 0.01;
        double max = 5000.00;

        double value = min + (max - min) * RANDOM.nextDouble();

        return Math.round(value * 100.0) / 100.0;
    }
}