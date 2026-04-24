package com.smartcampus.resource;

import com.smartcampus.exception.RoomNotFoundException;
import com.smartcampus.exception.RoomNotEmptyException;
import com.smartcampus.model.Room;
import com.smartcampus.store.DataStore;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.ArrayList;
import java.util.List;

@Path("/rooms")
public class RoomResource {

    // --- GET all rooms ---
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getAllRooms() {
        List<Room> rooms = new ArrayList<>(DataStore.ROOMS.values());
        return Response.ok(rooms).build();
    }

    // --- POST: create a new room ---
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response createRoom(Room room) {
        if (room.getId() == null || room.getId().trim().isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new com.smartcampus.model.ErrorMessage("Room ID is required", 400,
                            "https://smartcampus.edu/api/v1/docs/errors"))
                    .type(MediaType.APPLICATION_JSON).build();
        }
        if (DataStore.ROOMS.containsKey(room.getId())) {
            return Response.status(Response.Status.CONFLICT)
                    .entity(new com.smartcampus.model.ErrorMessage(
                            "Room with ID '" + room.getId() + "' already exists", 409,
                            "https://smartcampus.edu/api/v1/docs/errors"))
                    .type(MediaType.APPLICATION_JSON).build();
        }
        if (room.getSensorIds() == null) {
            room.setSensorIds(new ArrayList<>());
        }
        DataStore.ROOMS.put(room.getId(), room);
        return Response.status(Response.Status.CREATED).entity(room).build();
    }

    // --- GET room by ID ---
    @GET
    @Path("/{roomId}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getRoomById(@PathParam("roomId") String roomId) {
        Room room = DataStore.ROOMS.get(roomId);
        if (room == null) {
            throw new RoomNotFoundException("Room with ID '" + roomId + "' was not found.");
        }
        return Response.ok(room).build();
    }

    // --- DELETE with safety constraint ---
    @DELETE
    @Path("/{roomId}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response deleteRoom(@PathParam("roomId") String roomId) {
        Room room = DataStore.ROOMS.get(roomId);
        if (room == null) {
            throw new RoomNotFoundException("Room with ID '" + roomId + "' was not found.");
        }
        // Part 2.2 — Business Logic: block deletion if sensors still assigned
        if (!room.getSensorIds().isEmpty()) {
            throw new RoomNotEmptyException(
                    "Room '" + roomId + "' cannot be deleted — it still has " +
                            room.getSensorIds().size() + " sensor(s) assigned: " + room.getSensorIds() +
                            ". Remove or reassign all sensors before decommissioning this room.");
        }
        DataStore.ROOMS.remove(roomId);
        return Response.noContent().build(); // 204
    }
}
