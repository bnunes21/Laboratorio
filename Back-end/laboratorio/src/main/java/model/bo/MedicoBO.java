package model.bo;

import java.sql.Connection;

import javax.transaction.UserTransaction;

import model.dao.BancoJTA;
import model.dao.FuncionarioDAO;
import model.dao.MedicoDAO;
import model.dao.UsuarioDAO;
import model.vo.FuncionarioVO;
import model.vo.MedicoVO;
import model.vo.UsuarioVO;

public class MedicoBO {

    public MedicoVO cadastrar(MedicoVO medicoVO) {

        UsuarioDAO usuarioDAO = new UsuarioDAO();
        MedicoDAO medicoDAO = new MedicoDAO();

        UserTransaction userTransaction = BancoJTA.getUserTransaction();
        Connection conn = BancoJTA.getConnectionJTA();

        try{
			userTransaction.begin();
			if(usuarioDAO.verificarExistenciaMedicoPorCpf(medicoVO, conn)) {
				medicoVO.setIdUsuario(-1);
				System.out.println("\nPaciente já cadastrado !!!");
			}else {
				UsuarioVO usuarioVO = usuarioDAO.cadastrar(medicoVO, conn);	
				medicoVO.setIdUsuario(usuarioVO.getIdUsuario());
				medicoVO= medicoDAO.cadastrar(medicoVO, conn);
			}
			
            userTransaction.commit();

        } catch (Exception e) {
            BancoJTA.rollbackJTA();
         
        } finally {
            BancoJTA.closeConnectionJTA(conn);
        }

        return medicoVO;
    }
    public boolean atualizar(MedicoVO medicoVO) {

        UsuarioDAO usuarioDAO = new UsuarioDAO();
        MedicoDAO medicoDAO = new MedicoDAO();

        UserTransaction tx = BancoJTA.getUserTransaction();
        Connection conn = BancoJTA.getConnectionJTA();

        boolean sucesso = false;

        try {
            tx.begin();

            usuarioDAO.atualizar(medicoVO, conn);
            medicoDAO.atualizar(medicoVO, conn);

            tx.commit();
            sucesso = true;

        } catch (Exception e) {
            BancoJTA.rollbackJTA();
        } finally {
            BancoJTA.closeConnectionJTA(conn);
        }

        return sucesso;
    }
    public MedicoVO buscarPorId(int idUsuario) {

	    UsuarioDAO usuarioDAO = new UsuarioDAO();
	    MedicoDAO medicoDAO = new MedicoDAO();
	    
	    Connection conn = BancoJTA.getConnectionJTA();
	    MedicoVO medico = null;

	    try {
	        medico = medicoDAO.buscarMedicoPorId(idUsuario, conn);

	    } catch (Exception e) {
	        e.printStackTrace();

	    } finally {
	        BancoJTA.closeConnectionJTA(conn);
	    }

	    return medico;
	}
  }