package maps;

import io.restassured.RestAssured;
import io.restassured.path.json.JsonPath;
import org.testng.annotations.Test;
import javax.swing.*;
import static Payloads.MapsPayloads.addPlaceRequestBody;
import static Payloads.MapsPayloads.updatePlaceRequestBody;
import static io.restassured.RestAssured.*;
import static org.hamcrest.core.IsEqual.equalTo;
import static org.testng.Assert.assertEquals;

public class MapsRequest {
    String newAddress = "10 street of bartenders";
    @Test
    public void testMapApi() {
        baseURI = "https://rahulshettyacademy.com/";
        String addPlaceResponse = given().queryParam("key","qaclick123")
    .header("Content-Type","application/json;charset=UTF-8")
                .body(addPlaceRequestBody())

                .when().post("maps/api/place/add/json")
                .then().assertThat().statusCode(200)
                //.log().body()
                .extract().response().asString();

        System.out.println(addPlaceResponse);

        JsonPath js = new JsonPath(addPlaceResponse);
        String placeId = js.getString("place_id");
        System.out.println("Place ID: "+ placeId);

        // update place_id from response

        given().queryParam("key","qaclick123")
                .header("Content-Type","application/json;charset=UTF-8")
                .body(updatePlaceRequestBody(placeId,newAddress))
                .when().put("maps/api/place/update/json")
                .then().assertThat().statusCode(200)
                .assertThat().body("msg", equalTo("Address successfully updated"))
                .log().all();

// Get place to verify the update
        String getPlaceResponse = given().queryParam("key","qaclick123")
                .queryParam("place_id", placeId)
                .header("Content-Type","application/json;charset=UTF-8")
                .when().get("maps/api/place/get/json")
                .then().assertThat().statusCode(200)
                .body("address",equalTo(newAddress))
                .extract().response().asString();
                 System.out.println(getPlaceResponse);
                 js =new JsonPath(getPlaceResponse);
                 js.getString("address");
                 String acutalAddress= js.getString("address");
                 assertEquals(acutalAddress,newAddress,"adress does not match");

          //Delete
        String deletePlaceResponse = given().queryParam("key", "qaclick123")
                .header("Content-Type", "application/json;charset=UTF-8")
                .body(updatePlaceRequestBody(placeId,newAddress))
                .when()
                .post("/maps/api/place/delete/json")
                .then()
                .assertThat().statusCode(200)
                .body("status", equalTo("OK")).extract().response().asString();

             System.out.println(deletePlaceResponse);

    }
}
