package tech.ada.resource;

import tech.ada.dto.JogoDTO;
import tech.ada.service.JogoService;
import jakarta.inject.Inject;
import jakarta.annotation.security.RolesAllowed;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

//Métodos HTTP: @GET, @POST, @PUT e @DELETE

@Path("/jogos")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class JogoResource {

    @Inject
    JogoService service;

    @GET
    public Response listar(@QueryParam("page") @DefaultValue("0") int page,
                           @QueryParam("size") @DefaultValue("10") int size) {
        return Response.ok(service.listar(page, size)).build();
    }


    @GET
    @Path("/titulo")
    public Response listarPorTitulo(@QueryParam("titulo") String titulo,
                                    @QueryParam("page") @DefaultValue("0") int page,
                                    @QueryParam("size") @DefaultValue("10") int size) {

        if (titulo == null || titulo.isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("O parâmetro 'titulo' é obrigatório.")
                    .build();
        }

        return Response.ok(service.listarPorTitulo(titulo, page, size)).build();
    }


    @POST
    @RolesAllowed("admin")
    public Response criar(@Valid JogoDTO dto) {
        service.salvar(dto);
        return Response.status(Response.Status.CREATED).build();
    }

    @PUT
    @Path("/{id}")
    public Response atualizar(@PathParam("id") Long id, @Valid JogoDTO dto) {
        service.atualizar(id, dto);
        return Response.ok().build();
    }


    @PATCH
    @Path("/{id}")
    public Response atualizarParcial(@PathParam("id") Long id, @Valid JogoDTO dto) {
        service.atualizarParcial(id, dto);
        return Response.ok().build();
    }

    @DELETE
    @Path("/{id}")
    public Response deletar(@PathParam("id") Long id) {
        service.deletar(id);
        return Response.noContent().build();
    }


    @POST
    @Path("/importar")
    @RolesAllowed("admin")
    public Response importar() {
        int quantidade = service.importarJogos();

        return Response.ok(
                "Importação concluída com sucesso. Jogos importados: " + quantidade
        ).build();
    }

}
