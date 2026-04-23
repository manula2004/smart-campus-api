package com.smartcampus.mapper;

import com.smartcampus.util.ErrorResponse;
import javax.ws.rs.NotFoundException;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;

@Provider
public class NotFoundExceptionMapper implements ExceptionMapper<NotFoundException> {
    @Override
    public Response toResponse(NotFoundException e) {
        return Response.status(Response.Status.NOT_FOUND)
                .entity(new ErrorResponse(404, "Not Found", 
                        "The requested resource was not found on this server."))
                .type(MediaType.APPLICATION_JSON)
                .build();
    }
}
