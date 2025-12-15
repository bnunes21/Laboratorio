package model.bo;

import java.sql.Connection;

import javax.transaction.UserTransaction;

import model.dao.BancoJTA;
import model.dao.PacienteDAO;
import model.dao.UsuarioDAO;
import model.vo.PacienteVO;
import model.vo.UsuarioVO;

public class PacienteBO {
	
	public PacienteVO cadastrar(PacienteVO pacienteVO) {
		UsuarioDAO usuarioDAO = new UsuarioDAO();
		PacienteDAO pacienteDAO = new PacienteDAO();
		
		UserTransaction userTransaction = BancoJTA.getUserTransaction(); // transação que esta sendo utilizada 
		Connection conn = BancoJTA.getConnectionJTA();
		
		try{
			userTransaction.begin();
			
			if(usuarioDAO.verificarExistenciaUsuarioPorCpf(pacienteVO, conn)) {
				pacienteVO.setIdUsuario(-1);
				System.out.println("\nPaciente já cadastrado !!!");
			}else {
				UsuarioVO usuarioVO = usuarioDAO.cadastrar(pacienteVO, conn);	
				pacienteVO.setIdUsuario(usuarioVO.getIdUsuario());
				pacienteVO= pacienteDAO.cadastrar(pacienteVO, conn);
			}
			
			
			userTransaction.commit();
			
		}catch (Exception erro) {
			BancoJTA.rollbackJTA();
			
		}finally {
			BancoJTA.closeConnectionJTA(conn);
		}
		return pacienteVO;
	}
	public boolean atualizar(PacienteVO pacienteVO) {

	    UsuarioDAO usuarioDAO = new UsuarioDAO();
	    PacienteDAO pacienteDAO = new PacienteDAO();

	    UserTransaction tx = BancoJTA.getUserTransaction();
	    Connection conn = BancoJTA.getConnectionJTA();

	    boolean sucesso = false;

	    try {
	        tx.begin();

	        usuarioDAO.atualizar(pacienteVO, conn);
	        pacienteDAO.atualizar(pacienteVO, conn);

	        tx.commit();
	        sucesso = true;

	    } catch (Exception e) {
	        BancoJTA.rollbackJTA();
	    } finally {
	        BancoJTA.closeConnectionJTA(conn);
	    }

	    return sucesso;
	}
	
	public PacienteVO buscarPorId(int idUsuario) {

	    UsuarioDAO usuarioDAO = new UsuarioDAO();
	    PacienteDAO pacienteDAO = new PacienteDAO();
	    
	    Connection conn = BancoJTA.getConnectionJTA();
	    PacienteVO paciente = null;

	    try {
	        paciente = pacienteDAO.buscarPorId(idUsuario, conn);

	    } catch (Exception e) {
	        e.printStackTrace();

	    } finally {
	        BancoJTA.closeConnectionJTA(conn);
	    }

	    return paciente;
	}


}
