import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import model.UserModel;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static data.UserData.*;
import static org.apache.http.HttpStatus.*;
import static org.hamcrest.CoreMatchers.notNullValue;
import static org.hamcrest.CoreMatchers.startsWith;
import static org.hamcrest.Matchers.equalTo;
import static steps.UserSteps.*;

public class LoginUserTest extends BaseApiTest {

    private UserModel user;
    private String accessToken;

    @Before
    public void setUp() {
        String email= getUniqueEmail();
        user = new UserModel(email, PASSWORD, NAME);
        createUser(user).then().statusCode(SC_OK);
    }


    @Test
    @DisplayName("Successful login")
    public void loginUserSuccess() {
        Response loginResponse = loginUser(user)
                .then()
                .log().all()
                .statusCode(SC_OK)
                .body("success", equalTo(true))
                .body("accessToken", startsWith("Bearer"))
                .body("refreshToken", notNullValue())
                .body("user.email", equalTo(user.getEmail()))
                .body("user.name", equalTo(user.getName()))
                .extract().response();
        accessToken = loginResponse.path("accessToken");

    }

    @Test
    @DisplayName("Login with wrong email")
    public void loginUserWrongEmail() {
        UserModel wrongEmail = new UserModel("wrong-" + getUniqueEmail(), PASSWORD, NAME);

        loginUser(wrongEmail)
                .then()
                .log().all()
                .statusCode(SC_UNAUTHORIZED)
                .body("success", equalTo(false))
                .body("message", equalTo("email or password are incorrect"));
    }

    @Test
    @DisplayName("Login with wrong password")
    public void loginUserWrongPassword() {
        UserModel wrongPassword = new UserModel(getUniqueEmail(), "0000", NAME);

        loginUser(wrongPassword)
                .then()
                .log().all()
                .statusCode(SC_UNAUTHORIZED)
                .body("success", equalTo(false))
                .body("message", equalTo("email or password are incorrect"));
    }



    @After
    public void cleanUp() {
        if (accessToken != null) {
            deleteUser(accessToken)
                    .then()
                    .statusCode(SC_ACCEPTED);
        }
    }
}

