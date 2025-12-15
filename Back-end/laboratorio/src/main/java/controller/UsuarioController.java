package controller;


import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import model.bo.UsuarioBO;
import model.vo.UsuarioVO;


@Path("/usuario")

public class UsuarioController {
	@POST
	@Path("/logar")
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	
		public UsuarioVO realizarLogin(UsuarioVO usuarioVO) {
			UsuarioBO usuarioBO = new UsuarioBO();
			return usuarioBO.realizarLogin(usuarioVO);
		}
	

	// @POST
//	@Path("/logar")
//	@Consumes(MediaType.APPLICATION_JSON)
//	@Produces(MediaType.APPLICATION_JSON)
//	public UsuarioVO realizarLogin(UsuarioVO usuarioVO) {
//
//	    UsuarioBO usuarioBO = new UsuarioBO();
//	    UsuarioVO usuario = usuarioBO.realizarLogin(usuarioVO);
//
//	    if (usuario == null) {
//	        // devolve um usuário com id = 0, para o front identificar erro
//	        UsuarioVO vazio = new UsuarioVO();
//	        vazio.setIdUsuario(0);
	//        return vazio;
//	    }

//	    return usuario;
//	}

//}
		
	
	
	
}
	