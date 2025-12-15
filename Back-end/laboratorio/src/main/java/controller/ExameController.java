package controller;

import java.util.List;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import model.bo.ExameBO;
import model.dao.ExameDAO;
import model.dto.ExameDTO;
import model.dto.RequisicaoExamesDTO;
import model.enums.Perfil;
import model.vo.ExameVO;
import model.vo.FuncionarioVO;
import model.vo.MedicoVO;
import model.vo.PacienteVO;
import model.vo.UsuarioVO;

@Path("/exame")
public class ExameController {

    private ExameBO exameBO = new ExameBO();

    // =====================================
    // CADASTRAR
    // =====================================
    @POST
    @Path("/cadastrar")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public ExameVO cadastrar(ExameVO exameVO) {

        FuncionarioVO funcionario = new FuncionarioVO();
        funcionario.setPerfil(Perfil.FUNCIONARIO); 

        return exameBO.cadastrar(exameVO, funcionario);
    }

    // =====================================
    // ATUALIZAR
    // =====================================
    @PUT
    @Path("/atualizar")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response atualizar(ExameVO exameVO) {

        FuncionarioVO funcionario = new FuncionarioVO();
        funcionario.setPerfil(Perfil.FUNCIONARIO);

        boolean ok = exameBO.atualizar(exameVO, funcionario);

        String json = "{\"sucesso\": " + ok + "}";

        return Response.ok(json).build();
    }

    
   /* @PUT
    @Path("/atualizar")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public boolean atualizar(ExameVO exameVO) {

        FuncionarioVO funcionario = new FuncionarioVO();
        funcionario.setPerfil(Perfil.FUNCIONARIO);

        return exameBO.atualizar(exameVO, funcionario);
    }
*/
      
    @DELETE
    @Path("/excluir/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response excluir(@PathParam("id") int id) {

        FuncionarioVO funcionario = new FuncionarioVO();
        funcionario.setPerfil(Perfil.FUNCIONARIO);

        boolean sucesso = exameBO.excluir(id, funcionario);

        String json = "{\"sucesso\":" + sucesso + "}";
        return Response.ok(json).build();
    }
    
 
    @POST
    @Path("/listarPorPaciente")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public List<RequisicaoExamesDTO> listarPorPaciente(UsuarioVO usuario) {

        PacienteVO paciente = new PacienteVO();
        paciente.setIdUsuario(usuario.getIdUsuario());

        return exameBO.listarRequisicoesPorPaciente(paciente);
    }

    // =====================================
    // LISTAR REQUISIÇÕES DO MÉDICO
    // =====================================
    @POST
    @Path("/listarPorMedico")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public List<RequisicaoExamesDTO> listarPorMedico(MedicoVO medico) {
        return exameBO.listarRequisicoesPorMedico(medico);
    }

    // =====================================
    // LISTAR EXAMES POR NÚMERO DO PEDIDO
    // =====================================
    @GET
    @Path("/listarPorPedido/{numeroPedido}")
    @Produces(MediaType.APPLICATION_JSON)
    public List<ExameDTO> listarPorPedido(
            @PathParam("numeroPedido") int numeroPedido) {
        return exameBO.listarExamesPorNumeroPedido(numeroPedido);
    }
    
    @GET
    @Path("/buscarPorId/{idExame}")
    @Produces(MediaType.APPLICATION_JSON)
    public ExameVO buscarPorId(@PathParam("idExame") int idExame) {
        return new ExameDAO().buscarPorId(idExame);
    }
}




/*  @DELETE
 @Path("/excluir/{id}")
 @Produces(MediaType.APPLICATION_JSON)
 public boolean excluir(@PathParam("id") int idExame) {

     FuncionarioVO funcionario = new FuncionarioVO();
     funcionario.setPerfil(Perfil.FUNCIONARIO);

     return exameBO.excluir(idExame, funcionario);
 }
*/
 // =====================================
 // LISTAR REQUISIÇÕES DO PACIENTE
 // =====================================


/*@Path("/exame")
public class ExameController {
	
	private ExameBO exameBO = new ExameBO();
	
	@POST
	@Path("/paciente")
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public List<RequisicaoExamesDTO> listarPorPaciente(PacienteVO pacienteVO) {
		return exameBO.listarRequisicoesPorPaciente(pacienteVO);
	}
	
	@POST
	@Path("/medico")
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public List<RequisicaoExamesDTO> listarPorMedico(MedicoVO medicoVO) {
		return exameBO.listarRequisicoesPorMedico(medicoVO);
	}
	
	@POST
	@Path("/pedido")
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public List<ExameDTO> listarPorNumeroPedido(ExameDTO exameDTO) {
		return exameBO.listarExamesPorNumeroPedido(exameDTO.getNumeroPedido());
	}
	
	//abscibadbcabdv
	@POST
	@Path("/cadastrar")
	public ExameVO cadastrar(ExameVO exame) {
	    return exameBO.cadastrar(exame);
	}

	@PUT
	@Path("/atualizar")
	public boolean atualizar(ExameVO exame) {
	    return exameBO.atualizar(exame);
	}

	@Path("/excluir")
	public boolean excluir(ExameVO exame) {
	    return exameBO.excluir(exame.getIdExame(), exame.getStatus());
	}

}
*/