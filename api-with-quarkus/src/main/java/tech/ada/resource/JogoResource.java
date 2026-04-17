package tech.ada.resource;

import tech.ada.dto.JogoDTO;
import tech.ada.dto.JogoPageResponseDTO;
import tech.ada.dto.JogoResponseDTO;
import tech.ada.service.JogoService;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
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
    public JogoPageResponseDTO listar(@QueryParam("page") @DefaultValue("0") @Min(0) int page,
                                      @QueryParam("size") @DefaultValue("10") @Min(1) int size) {
        return service.listar(page, size);
    }

    @GET
    @Path("/{id}")
    public JogoResponseDTO buscarPorId(@PathParam("id") Long id) {
        return service.buscarPorId(id);
    }


    @GET
    @Path("/titulo")
    public JogoPageResponseDTO listarPorTitulo(@QueryParam("titulo") @NotBlank String titulo,
                                               @QueryParam("page") @DefaultValue("0") @Min(0) int page,
                                               @QueryParam("size") @DefaultValue("10") @Min(1) int size) {
        return service.listarPorTitulo(titulo, page, size);
    }


    @POST
    public Response criar(@Valid JogoDTO dto) {
        return Response.status(Response.Status.CREATED)
                .entity(service.salvar(dto))
                .build();
    }

    @PUT
    @Path("/{id}")
    public JogoResponseDTO atualizar(@PathParam("id") Long id, @Valid JogoDTO dto) {
        return service.atualizar(id, dto);
    }

    @DELETE
    @Path("/{id}")
    public Response deletar(@PathParam("id") Long id) {
        service.deletar(id);
        return Response.noContent().build();
    }


    @POST
    @Path("/importar")
    public Response importar() {
        int quantidade = service.importarJogos();

        return Response.ok(
                "Importação concluída com sucesso. Jogos importados: " + quantidade
        ).build();
    }

}
