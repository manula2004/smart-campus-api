package com.smartcampus.dao;

import com.smartcampus.model.Room;
import com.smartcampus.model.Sensor;
import com.smartcampus.model.SensorReading;

public class DataStore {
    private static final GenericDAO<Room> roomDAO = new GenericDAO<>();
    private static final GenericDAO<Sensor> sensorDAO = new GenericDAO<>();
    private static final GenericDAO<SensorReading> readingDAO = new GenericDAO<>();

    public static GenericDAO<Room> getRoomDAO() {
        return roomDAO;
    }

    public static GenericDAO<Sensor> getSensorDAO() {
        return sensorDAO;
    }

    public static GenericDAO<SensorReading> getReadingDAO() {
        return readingDAO;
    }
}
