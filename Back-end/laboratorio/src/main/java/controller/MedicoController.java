package controller;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import model.bo.MedicoBO;
import model.bo.PacienteBO;
import model.vo.MedicoVO;
import model.vo.PacienteVO;

@Path("/medico")
public class MedicoController {
		@POST
		@Path("/cadastrar")
		@Consumes(MediaType.APPLICATION_JSON)
		@Produces(MediaType.APPLICATION_JSON)
		
		public MedicoVO cadastrar(MedicoVO medicoVO) {
			MedicoBO medicoBO = new MedicoBO();
			return medicoBO.cadastrar(medicoVO);
		}
		
	    @POST
	    @Path("/atualizar")
	    @Consumes(MediaType.APPLICATION_JSON)
	    @Produces(MediaType.APPLICATION_JSON)
	    public Response atualizar(MedicoVO medicoVO) {
	        MedicoBO medicoBO = new MedicoBO();
	        boolean sucesso = medicoBO.atualizar(medicoVO);
	        return Response
	                .ok("{\"sucesso\": " + sucesso + "}")
	                .build();
	    }
	       	    
	    @GET
	    @Path("/buscar/{id}")
	    @Produces(MediaType.APPLICATION_JSON)
	    public MedicoVO buscarPorId(@PathParam("id") int id) {
	        MedicoBO medicoBO = new MedicoBO();
	        return medicoBO.buscarPorId(id);
	    }
	}
	

