import io.qameta.allure.Description;
import io.qameta.allure.Step;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import model.OrderModel;
import model.UserModel;
import org.hamcrest.CoreMatchers;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static data.UserData.*;
import static io.restassured.RestAssured.given;
import static org.apache.http.HttpStatus.*;
import static org.hamcrest.CoreMatchers.startsWith;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;
import static steps.OrderSteps.createOrder;
import static steps.UserSteps.createUser;
import static steps.UserSteps.loginUser;

public class CreateOrderTest extends BaseApiTest {

    private List<String> ingredients;
    private UserModel user;
    private String accessToken;
    private List<String> ingredientsInc;

    @Before
    public void setUp() {
        prepareIngredients();
        createNewUser();
        prepareIncIngredients();
    }
    @Step("Получить и подготовить 3 случайных ID ингредиентов")
        private void prepareIngredients() {
        Response ingredientsResponse = given()
                .get("/api/ingredients");

        ingredientsResponse.then().statusCode(SC_OK);

        List<String> allIds = ingredientsResponse.jsonPath().getList("data._id");

        ingredients = new java.util.ArrayList<>();
        java.util.Random random = new java.util.Random();
        while (ingredients.size() < 3) {
            String id = allIds.get(random.nextInt(allIds.size()));
            if (!ingredients.contains(id)) {
                ingredients.add(id);
            }
        }
    }

    @Step("Получить и подготовить 3 случайных ID ингредиентов (с некорректными значениями)")
    private void prepareIncIngredients() {

        Response ingredientsIncResponse = given()
                .get("/api/ingredients");

        ingredientsIncResponse.then().statusCode(SC_OK);

        List<String> allIds = ingredientsIncResponse.jsonPath().getList("data._id");

        ingredientsInc = new java.util.ArrayList<>();
        java.util.Random random = new java.util.Random();
        while (ingredientsInc.size() < 2) {
            String id = allIds.get(random.nextInt(allIds.size()));
            if (!ingredientsInc.contains(id)) {
                ingredientsInc.add(id);
            }
        }
        String brokenId = "invalid_id_" + random.nextInt(1000);
        ingredientsInc.add(brokenId);
    }



    @Step("Создать пользователя и получить accessToken")
    private void createNewUser() {
        
        user = new UserModel(getUniqueEmail(), PASSWORD, NAME);
        Response firstResponse = createUser(user);
        accessToken = firstResponse.path("accessToken");
        firstResponse
                .then()
                .statusCode(SC_OK)
                .body("success", equalTo(true));

    }


    @Test
    @DisplayName("Create order without registration")
    @Description("Test for creation order without registration successfully")
    public void testCreateOrderSuccessfully() {
        OrderModel order = new OrderModel(ingredients);
        Response response = createOrder(order);
        response
                .then()
                .log().all()
                .statusCode(SC_OK)
                .body("success", equalTo(true))
                .body("name", notNullValue())
                .body("order.number", notNullValue());
    }

    @Test
    @DisplayName("Create order without ingredients")
    @Description("Test for creation order without ingredients")
    public void testCreateOrderNoIngredients() {
        OrderModel order = new OrderModel(new ArrayList<>());
       
        Response response = createOrder(order);
        response
                .then()
                .log().all()
                .statusCode(SC_BAD_REQUEST)
                .body("success", equalTo(false))
                .body("message", equalTo("Ingredient ids must be provided"));

    }

    @Test
    @DisplayName("Create order with registration and ingredients")
    @Description("Test for creation order with registration and ingredients")
    public void testCreateOrderWithRegistrationAndIngredients() {
        Response loginResponse = loginUser(user)
                .then()
                .log().all()
                .statusCode(SC_OK)
                .body("success", equalTo(true))
                .body("accessToken", startsWith("Bearer"))
                .body("refreshToken", CoreMatchers.notNullValue())
                .body("user.email", equalTo(user.getEmail()))
                .body("user.name", equalTo(user.getName()))
                .extract().response();
        accessToken = loginResponse.path("accessToken");

        OrderModel order = new OrderModel(ingredients);
        Response response = createOrder(order);
        response
                .then()
                .log().all()
                .statusCode(SC_OK)
                .body("success", equalTo(true))
                .body("name", notNullValue())
                .body("order.number", notNullValue());

    }

    @Test
    @DisplayName("Create order with incorrect ingredients")
    @Description("Test for creation order with incorrect ingredients")
    public void testCreateOrderWithIncorrectIngredients() {
        Response loginResponse = loginUser(user)
                .then()
                .log().all()
                .statusCode(SC_OK)
                .body("success", equalTo(true))
                .body("accessToken", startsWith("Bearer"))
                .body("refreshToken", CoreMatchers.notNullValue())
                .body("user.email", equalTo(user.getEmail()))
                .body("user.name", equalTo(user.getName()))
                .extract().response();
        accessToken = loginResponse.path("accessToken");

        OrderModel order = new OrderModel(ingredientsInc);
        Response response = createOrder(order);
        response
                .then()
                .log().all()
                .statusCode(SC_INTERNAL_SERVER_ERROR);

    }
}
