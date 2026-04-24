package com.smartcampus.store;

import com.smartcampus.model.Room;
import com.smartcampus.model.Sensor;
import com.smartcampus.model.SensorReading;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DataStore {

    // Primary collections
    public static final Map<String, Room> ROOMS = new HashMap<>();
    public static final Map<String, Sensor> SENSORS = new HashMap<>();

    // Readings stored per sensor: sensorId -> list of readings
    public static final Map<String, List<SensorReading>> SENSOR_READINGS = new HashMap<>();

    // Seed with realistic sample data for demonstration
    static {
        // --- Rooms ---
        Room r1 = new Room("LIB-301", "Library Quiet Study", 50);
        Room r2 = new Room("LAB-101", "Computer Science Lab A", 30);
        Room r3 = new Room("HALL-001", "Main Lecture Hall", 200);
        ROOMS.put(r1.getId(), r1);
        ROOMS.put(r2.getId(), r2);
        ROOMS.put(r3.getId(), r3);

        // --- Sensors ---
        Sensor s1 = new Sensor("TEMP-001", "Temperature", "ACTIVE", 22.5, "LIB-301");
        Sensor s2 = new Sensor("CO2-001", "CO2", "ACTIVE", 410.0, "LIB-301");
        Sensor s3 = new Sensor("OCC-001", "Occupancy", "MAINTENANCE", 0.0, "LAB-101");
        Sensor s4 = new Sensor("TEMP-002", "Temperature", "ACTIVE", 21.0, "HALL-001");
        SENSORS.put(s1.getId(), s1);
        SENSORS.put(s2.getId(), s2);
        SENSORS.put(s3.getId(), s3);
        SENSORS.put(s4.getId(), s4);

        // Link sensors to rooms
        ROOMS.get("LIB-301").getSensorIds().add("TEMP-001");
        ROOMS.get("LIB-301").getSensorIds().add("CO2-001");
        ROOMS.get("LAB-101").getSensorIds().add("OCC-001");
        ROOMS.get("HALL-001").getSensorIds().add("TEMP-002");

        // --- Initial Readings ---
        List<SensorReading> readings1 = new ArrayList<>();
        readings1.add(new SensorReading("READ-001", System.currentTimeMillis() - 60000, 22.0));
        readings1.add(new SensorReading("READ-002", System.currentTimeMillis() - 30000, 22.5));
        SENSOR_READINGS.put("TEMP-001", readings1);

        List<SensorReading> readings2 = new ArrayList<>();
        readings2.add(new SensorReading("READ-003", System.currentTimeMillis() - 45000, 408.0));
        SENSOR_READINGS.put("CO2-001", readings2);

        SENSOR_READINGS.put("OCC-001", new ArrayList<>());
        SENSOR_READINGS.put("TEMP-002", new ArrayList<>());
    }
}
