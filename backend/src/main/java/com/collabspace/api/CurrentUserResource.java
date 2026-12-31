package com.collabspace.api;

import jakarta.annotation.security.RolesAllowed;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import org.eclipse.microprofile.jwt.JsonWebToken;

import java.util.LinkedHashMap;
import java.util.Map;

@Path("/me")
@RequestScoped
@Produces(MediaType.APPLICATION_JSON)
public class CurrentUserResource {

    @Inject
    private JsonWebToken jwt;

    @GET
    @RolesAllowed("user")
    public Map<String, Object> getCurrentUser() {

        Map<String, Object> user = new LinkedHashMap<>();

        user.put("subject", jwt.getSubject());

        user.put(
                "username",
                jwt.getClaim("preferred_username")
        );

        user.put("issuer", jwt.getIssuer());

        user.put("groups", jwt.getGroups());

        return user;
    }
}