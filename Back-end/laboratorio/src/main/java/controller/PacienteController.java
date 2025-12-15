package controller;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import model.bo.PacienteBO;
import model.vo.PacienteVO;

@Path("/paciente")
public class PacienteController {

    @POST
    @Path("/cadastrar")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public PacienteVO cadastrar(PacienteVO pacienteVO) {
        PacienteBO pacienteBO = new PacienteBO();
        return pacienteBO.cadastrar(pacienteVO);
    }

    @POST
    @Path("/atualizar")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response atualizar(PacienteVO pacienteVO) {

        PacienteBO pacienteBO = new PacienteBO();
        boolean sucesso = pacienteBO.atualizar(pacienteVO);

        return Response
                .ok("{\"sucesso\": " + sucesso + "}")
                .build();
    }
    
    @GET
    @Path("/buscar/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public PacienteVO buscarPorId(@PathParam("id") int id) {
        PacienteBO pacienteBO = new PacienteBO();
        return pacienteBO.buscarPorId(id);
    }

    
}

