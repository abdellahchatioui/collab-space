package com.collabspace.workspace.api;

import com.collabspace.workspace.api.dto.WorkspaceRequest;
import com.collabspace.workspace.api.dto.WorkspaceResponse;
import com.collabspace.workspace.domain.Workspace;
import com.collabspace.workspace.service.WorkspaceService;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;

import java.util.List;
import java.util.UUID;

@Path("/workspaces")
@RequestScoped
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class WorkspaceResource {

    @Inject
    private WorkspaceService workspaceService;

    // Create a workspace
    @POST
    public Response create(
            @NotNull @Valid WorkspaceRequest request,
            @Context UriInfo uriInfo
    ) {

        Workspace workspace = workspaceService.create(
                request.getName(),
                request.getDescription()
        );

        var location = uriInfo.getAbsolutePathBuilder()
                .path(workspace.getId().toString())
                .build();

        return Response.created(location)
                .entity(new WorkspaceResponse(workspace))
                .build();
    }

    // Get all workspaces
    @GET
    public List<WorkspaceResponse> findAll() {

        return workspaceService.findAll()
                .stream()
                .map(WorkspaceResponse::new)
                .toList();
    }

    // Get one workspace
    @GET
    @Path("/{id}")
    public Response findById(@PathParam("id") UUID id) {

        return workspaceService.findById(id)
                .map(WorkspaceResponse::new)
                .map(response -> Response.ok(response).build())
                .orElseGet(() ->
                        Response.status(Response.Status.NOT_FOUND).build()
                );
    }

    // Update a workspace
    @PUT
    @Path("/{id}")
    public Response update(
            @PathParam("id") UUID id,
            @NotNull @Valid WorkspaceRequest request
    ) {

        return workspaceService.update(
                        id,
                        request.getName(),
                        request.getDescription()
                )
                .map(WorkspaceResponse::new)
                .map(response -> Response.ok(response).build())
                .orElseGet(() ->
                        Response.status(Response.Status.NOT_FOUND).build()
                );
    }

    // Delete a workspace
    @DELETE
    @Path("/{id}")
    public Response delete(@PathParam("id") UUID id) {

        boolean deleted = workspaceService.delete(id);

        if (!deleted) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        return Response.noContent().build();
    }
}