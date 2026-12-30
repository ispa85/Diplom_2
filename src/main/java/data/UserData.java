package data;

import com.github.javafaker.Faker;

import java.util.UUID;

public class UserData {
    static Faker user = new Faker();
    public static String getUniqueEmail() {
        return user.internet().emailAddress().replace("@", "+" + UUID.randomUUID() + "@");
    }
    public static final String PASSWORD = user.regexify("[0-9]{4}");
    public static final String NAME = "Irina";
    public static final String USER_PATH_CREATE = "/api/auth/register";
    public static final String USER_PATH_LOGIN = "/api/auth/login";
    public static final String USER_PATH_DELETE = "/api/auth/user";
}
