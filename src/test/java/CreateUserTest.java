import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import model.UserModel;
import org.junit.After;
import org.junit.Test;

import static data.UserData.*;
import static org.apache.http.HttpStatus.*;
import static org.hamcrest.Matchers.equalTo;
import static steps.UserSteps.*;

public class CreateUserTest extends BaseApiTest {
    private UserModel user;
    private String accessToken;

    @Test
    @DisplayName("Create user")
    @Description("Test to create user")
    public void testCreateUserSuccess() {
        String email = getUniqueEmail();
        user = new UserModel(email, PASSWORD, NAME);
        Response response = createUser(user);
        accessToken = response.path("accessToken");
        response
                .then()
                .log().all()
                .statusCode(SC_OK)
                .body("success", equalTo(true));
    }

    @Test
    @DisplayName("Create user with existing email")
    @Description("Test to create user with existing email")
    public void createUserWithExistingEmail() {
        user = new UserModel(getUniqueEmail(), PASSWORD, NAME);
        Response firstResponse = createUser(user);
        accessToken = firstResponse.path("accessToken");
        firstResponse
                .then()
                .statusCode(SC_OK)
                .body("success", equalTo(true));

        UserModel duplicate = new UserModel(user.getEmail(), user.getPassword(), user.getName());
        createUser(duplicate)
                .then()
                .log().all()
                .statusCode(SC_FORBIDDEN)
                .body("success", equalTo(false))
                .body("message", equalTo("User already exists"));
    }

    @Test
    @DisplayName("Create user with empty email")
    @Description("Test to create user with empty email")
    public void createUserWithEmptyEmail() {

        user = new UserModel("", PASSWORD, NAME);
        createUser(user)
                .then()
                .log().all()
                .statusCode(SC_FORBIDDEN)
                .body("success", equalTo(false))
                .body("message", equalTo("Email, password and name are required fields"));


    }

    @Test
    @DisplayName("Create user with empty password")
    @Description("Test to create user with empty password")
    public void createUserWithEmptyPassword() {
        String email = getUniqueEmail();

        user = new UserModel(email, "", NAME);
        createUser(user)
                .then()
                .log().all()
                .statusCode(SC_FORBIDDEN)
                .body("message", equalTo("Email, password and name are required fields"));
    }

    @Test
    @DisplayName("Create user with empty name")
    @Description("Test to create user with empty name")
    public void createUserWithEmptyName() {
        String email = getUniqueEmail();
        user = new UserModel(email, PASSWORD, "");
        createUser(user)
                .then()
                .log().all()
                .statusCode(SC_FORBIDDEN)
                .body("message", equalTo("Email, password and name are required fields"));
    }

    @After
    public void cleanUp() {
        if (accessToken != null) {
            Response response = deleteUser(accessToken);
            System.out.println("Delete response: " + response.asString());
            response.then()
                    .statusCode(SC_ACCEPTED);
        }

    }

}
