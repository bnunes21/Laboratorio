package model.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import model.enums.Perfil;
import model.vo.MedicoVO;
import model.vo.PacienteVO;
import model.vo.UsuarioVO;

public class MedicoDAO {
	
	public MedicoVO cadastrar(MedicoVO medicoVO, Connection conn) {
		String query = "INSERT INTO medico (idmedico, crm, especialidade) " + "VALUES(?,?, ?)";		
		PreparedStatement pstmt = Banco.getPreparedStatement(conn, query);
		
		
		try {
			pstmt.setInt(1, medicoVO.getIdUsuario());
			pstmt.setString(2, medicoVO.getCrm());
			pstmt.setString(3, medicoVO.getEspecialidade());
			pstmt.execute();
		}catch (SQLException erro) {
			erro.printStackTrace();
			System.out.println("Erro ao executar a query do método cadastrar paciente!");
			System.out.println("Erro: " +erro.getMessage());
		}
		
		return medicoVO;
	}
	public boolean atualizar(MedicoVO medicoVO, Connection conn) {

	    String sql = "UPDATE medico SET crm = ?, especialidade = ? WHERE idmedico = ?";
	    PreparedStatement pstmt = Banco.getPreparedStatement(conn, sql);
	    boolean atualizado = false;

	    try {
	        pstmt.setString(1, medicoVO.getCrm());
	        pstmt.setString(2, medicoVO.getEspecialidade());
	        pstmt.setInt(3, medicoVO.getIdUsuario());

	        atualizado = (pstmt.executeUpdate() > 0);

	    } catch (SQLException e) {
	        e.printStackTrace();
	        System.out.println("Erro ao atualizar médico!");
	    }

	    return atualizado;
	}
	public MedicoVO buscarMedicoPorId(int id, Connection conn) {

	    String sql = "SELECT u.idusuario, u.nome, u.cpf, u.email, u.login, u.senha, u.perfil, " +
	                 "m.crm, m.especialidade " +
	                 "FROM usuario u " +
	                 "JOIN medico m ON u.idusuario = m.idmedico " +
	                 "WHERE u.idusuario = ?";

	    PreparedStatement pstmt = null;
	    ResultSet resultado = null;
	    MedicoVO medico = null;

	    try {
	        pstmt = Banco.getPreparedStatement(conn, sql);
	        pstmt.setInt(1, id);

	        resultado = pstmt.executeQuery();

	        if (resultado.next()) {
	            medico = new MedicoVO();
	            medico.setIdUsuario(resultado.getInt("idusuario"));
	            medico.setNome(resultado.getString("nome"));
	            medico.setCpf(resultado.getString("cpf"));
	            medico.setEmail(resultado.getString("email"));
	            medico.setLogin(resultado.getString("login"));
	            medico.setSenha(resultado.getString("senha"));
	            medico.setPerfil(model.enums.Perfil.valueOf(resultado.getString("perfil")));
	            medico.setCrm(resultado.getString("crm"));
	            medico.setEspecialidade(resultado.getString("especialidade"));
	        }

	    } catch (SQLException erro) {
	        erro.printStackTrace();
	        System.out.println("Erro ao buscar medico!");
	        System.out.println("Erro: " + erro.getMessage());
	    }

	    return medico;
	}


}





