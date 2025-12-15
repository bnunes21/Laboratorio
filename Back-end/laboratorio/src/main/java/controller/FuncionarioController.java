package controller;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import model.bo.FuncionarioBO;
import model.bo.MedicoBO;
import model.vo.FuncionarioVO;
import model.vo.MedicoVO;

@Path("/funcionario")
	public class FuncionarioController {

	    @POST
	    @Path("/cadastrar")
	    @Consumes(MediaType.APPLICATION_JSON)
	    @Produces(MediaType.APPLICATION_JSON)
	    public FuncionarioVO cadastrar(FuncionarioVO funcionarioVO) {
	        FuncionarioBO funcionarioBO = new FuncionarioBO();
	        return funcionarioBO.cadastrar(funcionarioVO);
	    }
	    @POST
	    @Path("/atualizar")
	    @Consumes(MediaType.APPLICATION_JSON)
	    @Produces(MediaType.APPLICATION_JSON)
	    public Response atualizar(FuncionarioVO funcionarioVO) {
	        FuncionarioBO funcionarioBO = new FuncionarioBO();
	        boolean sucesso = funcionarioBO.atualizar(funcionarioVO);
	        return Response
	                .ok("{\"sucesso\": " + sucesso + "}")
	                .build();
	    }
	    	  	    
	    @GET
	    @Path("/buscar/{id}")
	    @Produces(MediaType.APPLICATION_JSON)
	    public FuncionarioVO buscarPorId(@PathParam("id") int id) {
	        FuncionarioBO funcionarioBO = new FuncionarioBO();
	        return funcionarioBO.buscarPorId(id);
	    }
	}
	
