package edu.campus.library.api;

import edu.campus.library.service.LoanService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.io.IOException;
import java.util.Map;

@Path("/lab")
@ApplicationScoped
@Produces(MediaType.APPLICATION_JSON)
public class LabTransactionResource {

    @Inject
    private LoanService service;

    private void checkEnabled() {
        if (!Boolean.getBoolean("library.lab.demo")) {
            throw new NotFoundException();
        }
    }

    @POST
    @Path("/rollback/runtime/{bookId}")
    public Response runtimeRollback(@PathParam("bookId") long bookId) {
        checkEnabled();

        try {
            service.runtimeRollbackDemo(bookId);
        } catch (IllegalStateException expected) {
            return Response.ok(Map.of("result", "Runtime exception triggered")).build();
        }

        return Response.serverError().build();
    }

    @POST
    @Path("/checked/commit/{bookId}")
    public Response checkedCommit(
            @PathParam("bookId") long bookId
    ) {
        checkEnabled();

        try {
            service.checkedCommitDemo(bookId);
        } catch (IOException expected) {
            return Response.ok(Map.of("result", "Checked exception triggered")).build();
        }

        return Response.serverError().build();
    }

    @POST
    @Path("/checked/rollback/{bookId}")
    public Response checkedRollback(@PathParam("bookId") long bookId) {
        checkEnabled();

        try {
            service.checkedRollbackDemo(bookId);
        } catch (IOException expected) {
            return Response.ok(Map.of("result", "Checked exception with rollbackOn triggered")).build();
        }

        return Response.serverError().build();
    }
}
