package com.smartcampus.resource;

import com.smartcampus.dao.DataStore;
import com.smartcampus.dao.GenericDAO;
import com.smartcampus.exception.LinkedResourceNotFoundException;
import com.smartcampus.model.Room;
import com.smartcampus.model.Sensor;
import com.smartcampus.model.SensorReading;
import java.util.Collection;
import java.util.stream.Collectors;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import com.smartcampus.resource.SensorReadingResource;

@Path("/sensors")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SensorResource {

    private final GenericDAO<Sensor> sensorDAO = DataStore.getSensorDAO();
    private final GenericDAO<Room> roomDAO = DataStore.getRoomDAO();
    private final GenericDAO<SensorReading> readingDAO = DataStore.getReadingDAO();

    @GET
    public Response getSensors(@QueryParam("type") String type) {
        Collection<Sensor> all = sensorDAO.findAll();
        if (type != null && !type.isEmpty()) {
            all = all.stream()
                     .filter(s -> s.getType().equalsIgnoreCase(type))
                     .collect(Collectors.toList());
        }
        return Response.ok(all).build();
    }

    @POST
    public Response createSensor(Sensor sensor) {
        if (!roomDAO.exists(sensor.getRoomId())) {
            throw new LinkedResourceNotFoundException("Room " + sensor.getRoomId() + " does not exist.");
        }
        
        sensorDAO.save(sensor);
        
        Room room = roomDAO.findById(sensor.getRoomId());
        if (room.getSensorIds() == null) {
            room.setSensorIds(new java.util.ArrayList<>());
        }
        if (!room.getSensorIds().contains(sensor.getId())) {
            room.getSensorIds().add(sensor.getId());
        }
        
        return Response.status(Response.Status.CREATED).entity(sensor).build();
    }

    @GET
    @Path("/{sensorId}")
    public Response getSensor(@PathParam("sensorId") String sensorId) {
        Sensor sensor = sensorDAO.findById(sensorId);
        if (sensor == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        return Response.ok(sensor).build();
    }

    @Path("/{sensorId}/readings")
    public SensorReadingResource getReadingResource(@PathParam("sensorId") String sensorId) {
        return new SensorReadingResource(sensorId, sensorDAO, readingDAO);
    }
}
