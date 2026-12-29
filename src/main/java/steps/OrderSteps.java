package steps;

import io.qameta.allure.Step;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import model.OrderModel;

import static data.OrderData.ORDER_PATH_CREATE;
import static io.restassured.RestAssured.given;

public class OrderSteps {

    @Step("Create order")
    public static Response createOrder(OrderModel order){
        return given()
                .log().all()
                .contentType(ContentType.JSON)
                .body(order)
                .when()
                .post(ORDER_PATH_CREATE)
                .then()
                .extract().response();
    }


}
