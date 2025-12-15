package model.bo;

import java.sql.Connection;

import javax.transaction.UserTransaction;

import model.dao.BancoJTA;
import model.dao.FuncionarioDAO;
import model.dao.PacienteDAO;
import model.dao.UsuarioDAO;
import model.vo.FuncionarioVO;
import model.vo.PacienteVO;
import model.vo.UsuarioVO;

public class FuncionarioBO {
	
	 public FuncionarioVO cadastrar(FuncionarioVO funcionarioVO) {

	        UsuarioDAO usuarioDAO = new UsuarioDAO();
	        FuncionarioDAO funcionarioDAO = new FuncionarioDAO();

	        UserTransaction userTransaction = BancoJTA.getUserTransaction();
	        Connection conn = BancoJTA.getConnectionJTA();

	        try {
	            userTransaction.begin();
	            if(usuarioDAO.verificarExistenciaFuncionarioPorCpf(funcionarioVO, conn)) {
	            	funcionarioVO.setIdUsuario(-1);
	            	System.out.println("nPaciente já Cadastrado !!!");
	            }else {
	            UsuarioVO usuarioVO = usuarioDAO.cadastrar(funcionarioVO, conn);
	            funcionarioVO.setIdUsuario(usuarioVO.getIdUsuario());

	            funcionarioVO = funcionarioDAO.cadastrar(funcionarioVO, conn);
}
	            userTransaction.commit();

	        } catch (Exception e) {
	            BancoJTA.rollbackJTA();
	        } finally {
	            BancoJTA.closeConnectionJTA(conn);
	        }

	        return funcionarioVO;
	    }
	 public boolean atualizar(FuncionarioVO funcionarioVO) {

		    UsuarioDAO usuarioDAO = new UsuarioDAO();
		    FuncionarioDAO funcionarioDAO = new FuncionarioDAO();

		    UserTransaction tx = BancoJTA.getUserTransaction();
		    Connection conn = BancoJTA.getConnectionJTA();

		    boolean sucesso = false;

		    try {
		        tx.begin();

		        usuarioDAO.atualizar(funcionarioVO, conn);
		        funcionarioDAO.atualizar(funcionarioVO, conn);

		        tx.commit();
		        sucesso = true;

		    } catch (Exception e) {
		        BancoJTA.rollbackJTA();
		    } finally {
		        BancoJTA.closeConnectionJTA(conn);
		    }

		    return sucesso;
		}
	 
		public FuncionarioVO buscarPorId(int idUsuario) {

		    UsuarioDAO usuarioDAO = new UsuarioDAO();
		    FuncionarioDAO funcionarioDAO = new FuncionarioDAO();
		    
		    Connection conn = BancoJTA.getConnectionJTA();
		    FuncionarioVO funcionario = null;

		    try {
		        funcionario = funcionarioDAO.buscarPorId(idUsuario, conn);

		    } catch (Exception e) {
		        e.printStackTrace();

		    } finally {
		        BancoJTA.closeConnectionJTA(conn);
		    }

		    return funcionario;
		}

}

