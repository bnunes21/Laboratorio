package model.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import javax.transaction.UserTransaction;

import model.enums.Perfil;
import model.vo.FuncionarioVO;
import model.vo.PacienteVO;

public class FuncionarioDAO {
	
	public FuncionarioVO cadastrar(FuncionarioVO funcionarioVO, Connection conn) {

    String sql = "INSERT INTO funcionario (idfuncionario, matricula, cargo) VALUES (?, ?, ?)";
    PreparedStatement pstmt = Banco.getPreparedStatement(conn, sql);

    try {
        pstmt.setInt(1, funcionarioVO.getIdUsuario());
        pstmt.setString(2, funcionarioVO.getMatricula());
        pstmt.setString(3, funcionarioVO.getCargo());
        pstmt.execute();
    } catch (SQLException e) {
        e.printStackTrace();
        System.out.println("Erro ao executar a query do método cadastrar funcionario!");
        System.out.println("Erro: " + e.getMessage());
    }

    return funcionarioVO;
}
	
	public boolean atualizar(FuncionarioVO funcionarioVO, Connection conn) {

	    String sql = "UPDATE funcionario SET matricula = ?, cargo = ? WHERE idfuncionario = ?";
	    PreparedStatement pstmt = Banco.getPreparedStatement(conn, sql);
	    boolean atualizado = false;

	    try {
	        pstmt.setString(1, funcionarioVO.getMatricula());
	        pstmt.setString(2, funcionarioVO.getCargo());
	        pstmt.setInt(3, funcionarioVO.getIdUsuario());

	        atualizado = (pstmt.executeUpdate() > 0);

	    } catch (SQLException e) {
	        e.printStackTrace();
	        System.out.println("Erro ao atualizar funcionário!");
	    }

	    return atualizado;
	}
	public FuncionarioVO buscarPorId(int id, Connection conn) {

	    String sql = "SELECT u.idusuario, u.nome, u.cpf, u.email, u.login, u.senha, u.perfil, " +
	                 "f.matricula, f.cargo " +
	                 "FROM usuario u " +
	                 "JOIN funcionario f ON u.idusuario = f.idfuncionario " +
	                 "WHERE u.idusuario = ?";

	    PreparedStatement pstmt = null;
	    ResultSet resultado = null;
	    FuncionarioVO funcionario = null;

	    try {
	        pstmt = Banco.getPreparedStatement(conn, sql);
	        pstmt.setInt(1, id);

	        resultado = pstmt.executeQuery();

	        if (resultado.next()) {
	        	funcionario = new FuncionarioVO();
	            funcionario.setIdUsuario(resultado.getInt("idusuario"));
	            funcionario.setNome(resultado.getString("nome"));
	            funcionario.setCpf(resultado.getString("cpf"));
	            funcionario.setEmail(resultado.getString("email"));
	            funcionario.setLogin(resultado.getString("login"));
	            funcionario.setSenha(resultado.getString("senha"));
	            funcionario.setPerfil(model.enums.Perfil.valueOf(resultado.getString("perfil")));
	            funcionario.setMatricula(resultado.getString("matricula"));
	            funcionario.setCargo(resultado.getString("cargo"));
	        }

	    } catch (SQLException erro) {
	        erro.printStackTrace();
	        System.out.println("Erro ao buscar funcionario!");
	        System.out.println("Erro: " + erro.getMessage());
	    }

	    return funcionario;
	}

}

