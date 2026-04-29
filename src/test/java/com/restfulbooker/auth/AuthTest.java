package com.restfulbooker.auth;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.testng.Assert;
import org.testng.annotations.*;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class AuthTest {

    private static HttpClient client;
    private static ObjectMapper mapper;
    private static String token;
    private static int bookingId;
    private static final String BASE_URL = "https://restful-booker.herokuapp.com";

    @BeforeSuite
    public void beforeSuite() {
        client = HttpClient.newHttpClient();
        mapper = new ObjectMapper();
        System.out.println("Suite started, HttpClient created");
    }

    @BeforeClass
    public void beforeClass() throws Exception {
        String requestBody = """
                {
                    "username": "admin",
                    "password": "password123"
                }
                """;

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/auth"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();


        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        JsonNode json = mapper.readTree(response.body());

        token = json.get("token").asText();
        System.out.println("Token retrieved: " + token + " ");
    }

    @BeforeMethod
    public void beforeMethod() {
        System.out.println("Starting test");
    }

    @Test
    public void getAllBookings() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/booking"))
                .header("Accept", "application/json")
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        System.out.println("GET /booking status: " + response.statusCode());
        System.out.println("GET /booking body: " + response.body());

        //assertions
        Assert.assertEquals(response.statusCode(), 200, "Status code should be 200");

        //read json
        JsonNode json = mapper.readTree(response.body());

        Assert.assertTrue(json.isArray(), "Response should be an array");
        Assert.assertTrue(json.size() > 0, "Response array should not be empty");

    }

    @Test
    public void createBooking() throws Exception {
        String requestBody = """
                {
                    "firstname": "John",
                    "lastname": "Doe",
                    "totalprice": 150,
                    "depositpaid": true,
                    "bookingdates": {
                        "checkin": "2024-01-01",
                        "checkout": "2024-01-10"
                    },
                    "additionalneeds": "Breakfast"
                }               
                """;

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/booking"))
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        System.out.println("POST /booking status: " + response.statusCode());
        System.out.println("POST /booking body: " + response.body());

//        Assert.assertEquals(response.statusCode(), 200, "Status code should be 200");

        JsonNode json = mapper.readTree(response.body());

        Assert.assertTrue(json.has("bookingid"), "Response should contain a bookingid");
        Assert.assertTrue(json.has("booking"), "Response should contain the booking details");

        // Extract and store the booking ID for use in other tests
        bookingId = json.get("bookingid").asInt();
        System.out.println("Booking ID: " + bookingId);

        // verify the data we sent came back correctly
        JsonNode booking = json.get("booking");
        Assert.assertEquals(booking.get("firstname").asText(), "John");
        Assert.assertEquals(booking.get("lastname").asText(), "Doe");
//        Assert.assertEquals(booking.get("totalprice").asInt(), 200);
        Assert.assertTrue(booking.get("depositpaid").asBoolean());
        Assert.assertEquals(booking.get("additionalneeds").asText(), "Breakfast");

    }

    @AfterMethod
    public void afterMethod() {
        System.out.println(" Test Finished ");
    }



    @Test
    public void updateBooking() throws IOException, InterruptedException {
        String requestBody = """
                {
                    "firstname": "Dae",
                    "lastname": "Daa",
                    "totalprice": 250,
                    "depositpaid": true,
                    "bookingdates": {
                        "checkin": "2023-01-01",
                        "checkout": "2025-01-10"
                    },
                    "additionalneeds": "Breakfast"
                }               
                """;

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/booking/" + bookingId))
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .header("Cookie", "token=" + token)
                .PUT(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        System.out.println("PUT /booking status: " + response.statusCode());
        System.out.println("PUT /booking body: " + response.body());

        JsonNode json = mapper.readTree(response.body());

        JsonNode booking = json.get("booking");
        Assert.assertTrue(json.has("firstname"));
        Assert.assertEquals(json.get("firstname").asText(), "Dae");

    }

    @AfterClass
    public void afterClass() {
        token = null;
        System.out.println("Token cleared, class finished");
    }

    @AfterSuite
    public void afterSuite() {
        client = null;
        System.out.println("Suite finished, HttpClient cleared");
    }

}