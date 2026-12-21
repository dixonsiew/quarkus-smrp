package org.smrp.controllers.setup;

import java.util.List;

import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.security.SecurityRequirement;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import org.smrp.dtos.CommonSetupDto;
import org.smrp.dtos.KeywordDto;
import org.smrp.models.CommonSetup;
import org.smrp.services.CommonSetupService;

import io.quarkus.security.Authenticated;
import io.quarkus.security.identity.SecurityIdentity;
import io.smallrye.mutiny.Uni;

import jakarta.validation.Valid;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;


@Tag(name = "Setup/Person Category Code")
@SecurityRequirement(name = "BearerAuth")
@Path("/api")
@Authenticated
public class PersonCategoryCodeResource extends BaseSetupResource {
    
    public PersonCategoryCodeResource(CommonSetupService commonSetupService, SecurityIdentity securityIdentity) {
        super(securityIdentity, commonSetupService, "person_category_code");
    }

    @GET 
    @Path("/lookup/person-category-codes")
    @Produces(MediaType.APPLICATION_JSON)
    public Uni<List<CommonSetup>> lookupList() {
        // String name = securityIdentity.getPrincipal().getName();
        // Long id = (Long) securityIdentity.getAttribute("id");
        return super.lookupList();
    }

    @APIResponse(
        content = @Content(
            mediaType = "application/json",
            schema = @Schema(implementation = CommonSetup[].class) // Key: use array class
        )
    )
    @GET
    @Path("/person-category-codes")
    @Produces(MediaType.APPLICATION_JSON)
    public Uni<Response> list(
        @QueryParam("_page") @DefaultValue("1") Integer page,
        @QueryParam("_limit") @DefaultValue("20") Integer limit,
        @QueryParam("sort") String sorts
    ) {
        return super.list(page, limit, sorts);
    }

    @APIResponse(
        content = @Content(
            mediaType = "application/json",
            schema = @Schema(implementation = CommonSetup[].class) // Key: use array class
        )
    )
    @POST
    @Path("/person-category-codes")
    @Produces(MediaType.APPLICATION_JSON)
    public Uni<Response> searchList(
        @Valid KeywordDto data,
        @QueryParam("_page") @DefaultValue("1") Integer page,
        @QueryParam("_limit") @DefaultValue("20") Integer limit,
        @QueryParam("sort") String sorts
    ) {
        return super.searchList(data, page, limit, sorts);
    }

    @POST
    @Path("/person-category-code")
    @Produces(MediaType.APPLICATION_JSON)
    public Uni<Response> create(@Valid CommonSetupDto data) {
        return super.create(data);
    }

    @GET
    @Path("/person-category-code/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public Uni<CommonSetup> edit(@PathParam("id") Long id) {
        return super.edit(id);
    }

    @PUT
    @Path("/person-category-code/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public Uni<Response> update(@PathParam("id") Long id, @Valid CommonSetupDto data) {
        return super.update(id, data);
    }

    @DELETE
    @Path("/person-category-code/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public Uni<Response> delete(@PathParam("id") Long id) {
        return super.delete(id);
    }
}
