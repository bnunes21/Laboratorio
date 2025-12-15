package model.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import model.vo.PacienteVO;

public class PacienteDAO {

	public PacienteVO cadastrar(PacienteVO pacienteVO, Connection conn) {
		String query = "INSERT INTO paciente (idpaciente, datanascimento) " + "VALUES(?,?)";		
		PreparedStatement pstmt = Banco.getPreparedStatement(conn, query);
		
		
		try {
			pstmt.setInt(1, pacienteVO.getIdUsuario());
			pstmt.setObject(2, pacienteVO.getDataNascimento());
			pstmt.execute();
		}catch (SQLException erro) {
			erro.printStackTrace();
			System.out.println("Erro ao executar a query do método cadastrar paciente!");
			System.out.println("Erro: " +erro.getMessage());
		}
		
		return pacienteVO;
	}

	public boolean atualizar(PacienteVO pacienteVO, Connection conn) {

	    String sql = "UPDATE paciente SET datanascimento = ? WHERE idpaciente = ?";
	    PreparedStatement pstmt = Banco.getPreparedStatement(conn, sql);
	    boolean atualizado = false;

	    try {
	        pstmt.setObject(1, pacienteVO.getDataNascimento());
	        pstmt.setInt(2, pacienteVO.getIdUsuario());

	        atualizado = (pstmt.executeUpdate() > 0);

	    } catch (SQLException e) {
	        e.printStackTrace();
	        System.out.println("Erro ao atualizar paciente!");
	    }

	    return atualizado;
	}
	public PacienteVO buscarPorId(int id, Connection conn) {

	    String sql = "SELECT u.idusuario, u.nome, u.cpf, u.email, u.login, u.senha, u.perfil, " +
	                 "p.datanascimento " +
	                 "FROM usuario u " +
	                 "JOIN paciente p ON u.idusuario = p.idpaciente " +
	                 "WHERE u.idusuario = ?";

	    PreparedStatement pstmt = null;
	    ResultSet resultado = null;
	    PacienteVO paciente = null;

	    try {
	        pstmt = Banco.getPreparedStatement(conn, sql);
	        pstmt.setInt(1, id);

	        resultado = pstmt.executeQuery();

	        if (resultado.next()) {
	            paciente = new PacienteVO();
	            paciente.setIdUsuario(resultado.getInt("idusuario"));
	            paciente.setNome(resultado.getString("nome"));
	            paciente.setCpf(resultado.getString("cpf"));
	            paciente.setEmail(resultado.getString("email"));
	            paciente.setLogin(resultado.getString("login"));
	            paciente.setSenha(resultado.getString("senha"));
	            paciente.setPerfil(model.enums.Perfil.valueOf(resultado.getString("perfil")));
	            paciente.setDataNascimento(resultado.getDate("datanascimento").toLocalDate());
	        }

	    } catch (SQLException erro) {
	        erro.printStackTrace();
	        System.out.println("Erro ao buscar paciente!");
	        System.out.println("Erro: " + erro.getMessage());
	    }

	    return paciente;
	}


}
