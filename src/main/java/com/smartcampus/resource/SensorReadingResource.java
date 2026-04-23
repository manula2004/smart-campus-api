package com.smartcampus.resource;

import com.smartcampus.dao.GenericDAO;
import com.smartcampus.exception.SensorUnavailableException;
import com.smartcampus.model.Sensor;
import com.smartcampus.model.SensorReading;
import java.util.Collection;
import java.util.UUID;
import java.util.stream.Collectors;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

public class SensorReadingResource {

    private final String sensorId;
    private final GenericDAO<Sensor> sensorDAO;
    private final GenericDAO<SensorReading> readingDAO;

    public SensorReadingResource(String sensorId, GenericDAO<Sensor> sensorDAO, GenericDAO<SensorReading> readingDAO) {
        this.sensorId = sensorId;
        this.sensorDAO = sensorDAO;
        this.readingDAO = readingDAO;
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Collection<SensorReading> getReadings() {
        return readingDAO.findAll().stream()
                .filter(r -> r.getSensorId().equals(sensorId))
                .collect(Collectors.toList());
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response addReading(SensorReading reading) {
        Sensor sensor = sensorDAO.findById(sensorId);
        if (sensor == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        if ("MAINTENANCE".equalsIgnoreCase(sensor.getStatus())) {
            throw new SensorUnavailableException("Sensor " + sensorId + " is currently under MAINTENANCE.");
        }

        // Complete reading details
        reading.setId(UUID.randomUUID().toString());
        reading.setSensorId(sensorId);
        reading.setTimestamp(System.currentTimeMillis());

        // Save reading
        readingDAO.save(reading);

        // Update sensor current value
        sensor.setCurrentValue(reading.getValue());
        sensorDAO.save(sensor);

        return Response.status(Response.Status.CREATED).entity(reading).build();
    }
}
