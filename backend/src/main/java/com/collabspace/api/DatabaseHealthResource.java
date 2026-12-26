package com.collabspace.api;

import jakarta.annotation.Resource;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

@Path("/health/database")
public class DatabaseHealthResource {

    private static final Logger LOGGER =
            Logger.getLogger(DatabaseHealthResource.class.getName());

    @Resource(lookup = "jdbc/CollabSpaceDS")
    private DataSource dataSource;

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response checkDatabaseConnection() {

        try (
                Connection connection = dataSource.getConnection();
                PreparedStatement statement =
                        connection.prepareStatement("SELECT 1");
                ResultSet resultSet = statement.executeQuery()
        ) {

            if (resultSet.next() && resultSet.getInt(1) == 1) {

                return Response.ok(
                        Map.of(
                                "application", "CollabSpace API",
                                "database", "PostgreSQL",
                                "status", "UP"
                        )
                ).build();
            }

        } catch (SQLException exception) {

            LOGGER.log(
                    Level.SEVERE,
                    "Database connection check failed",
                    exception
            );
        }

        return Response.status(Response.Status.SERVICE_UNAVAILABLE)
                .entity(
                        Map.of(
                                "application", "CollabSpace API",
                                "database", "PostgreSQL",
                                "status", "DOWN"
                        )
                )
                .build();
    }
}