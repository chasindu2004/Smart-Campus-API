package com.smartcampus.resource;

import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.HashMap;
import java.util.Map;

@Path("/")
public class DiscoveryResource {

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response discover() {
        Map<String, Object> response = new HashMap<>();

        // API Metadata
        response.put("api", "Smart Campus Sensor & Room Management API");
        response.put("version", "1.0");
        response.put("description", "RESTful API for managing campus rooms and IoT sensors");
        response.put("contact", "admin@smartcampus.edu");
        response.put("module", "5COSC022W Client-Server Architectures");

        // HATEOAS: hypermedia links to all primary resource collections
        Map<String, String> links = new HashMap<>();
        links.put("self", "/api/v1");
        links.put("rooms", "/api/v1/rooms");
        links.put("sensors", "/api/v1/sensors");
        response.put("_links", links);

        // Available endpoint hints
        Map<String, String> endpoints = new HashMap<>();
        endpoints.put("get_all_rooms", "GET    /api/v1/rooms");
        endpoints.put("get_room_by_id", "GET    /api/v1/rooms/{roomId}");
        endpoints.put("create_room", "POST   /api/v1/rooms");
        endpoints.put("delete_room", "DELETE /api/v1/rooms/{roomId}");
        endpoints.put("get_all_sensors", "GET    /api/v1/sensors");
        endpoints.put("filter_sensors_by_type", "GET    /api/v1/sensors?type=CO2");
        endpoints.put("get_sensor_by_id", "GET    /api/v1/sensors/{sensorId}");
        endpoints.put("create_sensor", "POST   /api/v1/sensors");
        endpoints.put("delete_sensor", "DELETE /api/v1/sensors/{sensorId}");
        endpoints.put("get_sensor_readings", "GET    /api/v1/sensors/{sensorId}/readings");
        endpoints.put("post_sensor_reading", "POST   /api/v1/sensors/{sensorId}/readings");
        response.put("availableEndpoints", endpoints);

        return Response.ok(response).build();
    }
}
