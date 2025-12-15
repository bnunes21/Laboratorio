package model.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import model.dto.ExameDTO;
import model.dto.RequisicaoExamesDTO;
import model.enums.StatusExame;
import model.vo.ExameVO;
import model.vo.MedicoVO;
import model.vo.PacienteVO;

public class ExameDAO {

    // listar por paciente
    public List<RequisicaoExamesDTO> listarPorPaciente(PacienteVO pacienteVO) {

        Connection conn = BancoJTA.getConnectionJTA();
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        List<RequisicaoExamesDTO> lista = new ArrayList<>();

        String sql = "SELECT "
                + " MIN(e.idexame) AS id, "
                + " e.numeropedido, "
                + " u.nome AS medico, "
                + " MIN(e.dataexame) AS dataexame "
                + "FROM exame e "
                + "JOIN medico m ON e.idmedico = m.idmedico "
                + "JOIN usuario u ON m.idmedico = u.idusuario "
                + "WHERE e.idpaciente = ? "
                + "GROUP BY e.numeropedido, u.nome "
                + "ORDER BY e.numeropedido;";

        try {
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, pacienteVO.getIdUsuario());
            rs = pstmt.executeQuery();

            while (rs.next()) {
                RequisicaoExamesDTO dto = new RequisicaoExamesDTO();

                dto.setId(rs.getInt("id"));
                dto.setNumeropedido(rs.getInt("numeropedido"));
                dto.setNome(rs.getString("medico"));
                dto.setDate(rs.getDate("dataexame").toLocalDate());

                lista.add(dto);
            }

        } catch (SQLException e) {
            System.out.println("Erro listar requisicoes por paciente: " + e.getMessage());
        } finally {
            Banco.closeResultSet(rs);
            Banco.closePreparedStatement(pstmt);
            Banco.closeConnection(conn);
        }

        return lista;
    }

    // lista por medico
    public List<RequisicaoExamesDTO> listarPorMedico(MedicoVO medicoVO) {

        Connection conn = BancoJTA.getConnectionJTA();
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        List<RequisicaoExamesDTO> lista = new ArrayList<>();

        String sql = "SELECT "
                + " MIN(e.idexame) AS id, "
                + " e.numeropedido, "
                + " up.nome AS paciente, "
                + " MIN(e.dataexame) AS dataexame "
                + "FROM exame e "
                + "JOIN paciente p ON e.idpaciente = p.idpaciente "
                + "JOIN usuario up ON p.idpaciente = up.idusuario "
                + "WHERE e.idmedico = ? "
                + "GROUP BY e.numeropedido, up.nome "
                + "ORDER BY e.numeropedido;";

        try {
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, medicoVO.getIdUsuario());
            rs = pstmt.executeQuery();

            while (rs.next()) {
                RequisicaoExamesDTO dto = new RequisicaoExamesDTO();

                dto.setId(rs.getInt("id"));
                dto.setNumeropedido(rs.getInt("numeropedido"));
                dto.setNome(rs.getString("paciente"));
                dto.setDate(rs.getDate("dataexame").toLocalDate());

                lista.add(dto);
            }

        } catch (SQLException e) {
            System.out.println("Erro listar requisicoes por medico: " + e.getMessage());
        } finally {
            Banco.closeResultSet(rs);
            Banco.closePreparedStatement(pstmt);
            Banco.closeConnection(conn);
        }

        return lista;
    }

    // listar por medico
    
    public List<ExameDTO> listar(int numeroPedido) {

        Connection conn = Banco.getConnection();
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        List<ExameDTO> lista = new ArrayList<>();

        String sql = "SELECT "
                + " e.idexame, e.idpaciente, up.nome AS nomePaciente, "
                + " e.idmedico, um.nome AS nomeMedico, "
                + " e.numeropedido, "
                + " e.idtipoexame, t.nome AS nomeTipoExame, "
                + " e.dataexame, e.observacoes, e.status, "
                + " l.idlaudo, l.datalaudo "
                + "FROM exame e "
                + "JOIN paciente p ON e.idpaciente = p.idpaciente "
                + "JOIN usuario up ON up.idusuario = p.idpaciente "
                + "JOIN medico m ON e.idmedico = m.idmedico "
                + "JOIN usuario um ON um.idusuario = m.idmedico "
                + "JOIN tipo_exame t ON t.idtipoexame = e.idtipoexame "
                + "LEFT JOIN laudo l ON l.idexame = e.idexame "
                + "WHERE e.numeropedido = ? "
                + "ORDER BY e.idexame;";

        try {
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, numeroPedido);
            rs = pstmt.executeQuery();

            while (rs.next()) {

                ExameDTO dto = new ExameDTO();

                dto.setIdExame(rs.getInt("idexame"));
                dto.setIdPaciente(rs.getInt("idpaciente"));
                dto.setPaciente(rs.getString("nomePaciente"));
                dto.setIdMedico(rs.getInt("idmedico"));
                dto.setMedico(rs.getString("nomeMedico"));
                dto.setNumeroPedido(rs.getInt("numeropedido"));
                dto.setIdTipoExame(rs.getInt("idtipoexame"));
                dto.setNomeExame(rs.getString("nomeTipoExame"));
                dto.setDataExame(rs.getDate("dataexame").toLocalDate());
                dto.setObservacoes(rs.getString("observacoes"));
                dto.setStatus(StatusExame.valueOf(rs.getString("status")));

                int idLaudo = rs.getInt("idlaudo");
                if (!rs.wasNull()) {
                    dto.setIdLaudo(idLaudo);

                    if (rs.getDate("datalaudo") != null) {
                        dto.setDataLaudo(rs.getDate("datalaudo").toLocalDate());
                    }
                }

                lista.add(dto);
            }

        } catch (SQLException e) {
            System.out.println("Erro listar exames por pedido: " + e.getMessage());
        } finally {
            Banco.closeResultSet(rs);
            Banco.closePreparedStatement(pstmt);
            Banco.closeConnection(conn);
        }

        return lista;
    }

    // verificar exame 
    public boolean verificarSeExiste(ExameVO exameVO) {

        Connection conn = Banco.getConnection();
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        boolean existe = false;

        String sql = "SELECT COUNT(*) AS qtd "
                + "FROM exame "
                + "WHERE idpaciente = ? "
                + "AND idmedico = ? "
                + "AND idtipoexame = ? "
                + "AND numeropedido = ?";

        try {
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, exameVO.getIdPaciente());
            pstmt.setInt(2, exameVO.getIdMedico());
            pstmt.setInt(3, exameVO.getIdTipoExame());
            pstmt.setInt(4, exameVO.getNumeroPedido());
            rs = pstmt.executeQuery();

            if (rs.next() && rs.getInt("qtd") > 0) {
                existe = true;
            }

        } catch (SQLException e) {
            System.out.println("Erro verificar exame existe: " + e.getMessage());
        } finally {
            Banco.closeResultSet(rs);
            Banco.closePreparedStatement(pstmt);
            Banco.closeConnection(conn);
        }

        return existe;
    }

    // cadastrar
    public ExameVO cadastrar(ExameVO exameVO) {

        Connection conn = Banco.getConnection();
        PreparedStatement pstmt = null;

        String sql = "INSERT INTO exame "
                + "(idpaciente, idmedico, idtipoexame, numeropedido, dataexame, observacoes, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try {
            pstmt = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS);

            pstmt.setInt(1, exameVO.getIdPaciente());
            pstmt.setInt(2, exameVO.getIdMedico());
            pstmt.setInt(3, exameVO.getIdTipoExame());
            pstmt.setInt(4, exameVO.getNumeroPedido());
            pstmt.setDate(5, java.sql.Date.valueOf(exameVO.getDataExame()));
            pstmt.setString(6, exameVO.getObservacoes());
            pstmt.setString(7, exameVO.getStatus().toString());

            pstmt.execute();

            ResultSet keys = pstmt.getGeneratedKeys();
            if (keys.next()) {
                exameVO.setIdExame(keys.getInt(1));
            }

        } catch (SQLException e) {
            System.out.println("Erro cadastrar exame: " + e.getMessage());
        } finally {
            Banco.closePreparedStatement(pstmt);
            Banco.closeConnection(conn);
        }

        return exameVO;
    }

    // atualizar 
    
    public boolean atualizar(ExameVO exameVO) {

        Connection conn = Banco.getConnection();
        PreparedStatement pstmt = null;

        boolean atualizou = false;

        String sql = "UPDATE exame SET "
                + "idpaciente = ?, idmedico = ?, idtipoexame = ?, "
                + "numeropedido = ?, dataexame = ?, observacoes = ?, status = ? "
                + "WHERE idexame = ?";

        try {
            pstmt = conn.prepareStatement(sql);

            pstmt.setInt(1, exameVO.getIdPaciente());
            pstmt.setInt(2, exameVO.getIdMedico());
            pstmt.setInt(3, exameVO.getIdTipoExame());
            pstmt.setInt(4, exameVO.getNumeroPedido());
            pstmt.setDate(5, java.sql.Date.valueOf(exameVO.getDataExame()));
            pstmt.setString(6, exameVO.getObservacoes());
            pstmt.setString(7, exameVO.getStatus().toString());
            pstmt.setInt(8, exameVO.getIdExame());

            atualizou = pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Erro atualizar exame: " + e.getMessage());
        } finally {
            Banco.closePreparedStatement(pstmt);
            Banco.closeConnection(conn);
        }

        return atualizou;
    }

    // excluir
    
    public boolean excluirExameDAO(ExameVO exameVO) {
        Connection conn = Banco.getConnection();
        Statement stmt = Banco.getStatement(conn);
        boolean retorno = false;

        String query = "DELETE FROM exame WHERE idexame = " + exameVO.getIdExame();
        try {
        	if(stmt.executeUpdate(query)==1) {
        		retorno = true;
        	}
        }catch (SQLException erro) {
        	System.out.println("Erro ao executar a query do excluirExame");
        	System.out.println("Erro: " + erro.getMessage());
        }finally {
        	Banco.closeStatement(stmt);
        	Banco.closeConnection(conn);
       	}
        return retorno;
        }

//metodos novos criados até aqui esta tudo funcionando executar teste
public ExameVO buscarPorId(int idExame) {

    String sql = "SELECT idexame, idpaciente, idmedico, idtipoexame, numeropedido, "
               + "dataexame, observacoes, status "
               + "FROM exame WHERE idexame = ?";

    Connection conn = Banco.getConnection();
    PreparedStatement pstmt = null;
    ResultSet rs = null;
    ExameVO exame = null;

    try {
        pstmt = conn.prepareStatement(sql);
        pstmt.setInt(1, idExame);
        rs = pstmt.executeQuery();

        if (rs.next()) {
            exame = new ExameVO();
            exame.setIdExame(rs.getInt("idexame"));
            exame.setIdPaciente(rs.getInt("idpaciente"));
            exame.setIdMedico(rs.getInt("idmedico"));
            exame.setIdTipoExame(rs.getInt("idtipoexame"));
            exame.setNumeroPedido(rs.getInt("numeropedido"));
            exame.setDataExame(rs.getDate("dataexame").toLocalDate());
            exame.setObservacoes(rs.getString("observacoes"));
            exame.setStatus(StatusExame.valueOf(rs.getString("status")));
        }

    } catch (SQLException e) {
        System.out.println("Erro buscar exame por ID: " + e.getMessage());
    } finally {
        Banco.closeResultSet(rs);
        Banco.closePreparedStatement(pstmt);
        Banco.closeConnection(conn);
    }

    return exame;
}
public boolean atualizarStatus(ExameVO exame) {

    String sql = "UPDATE exame SET status = ? WHERE idexame = ?";

    Connection conn = Banco.getConnection();
    PreparedStatement pstmt = null;
    boolean sucesso = false;

    try {
        pstmt = conn.prepareStatement(sql);
        pstmt.setString(1, exame.getStatus().name());
        pstmt.setInt(2, exame.getIdExame());

        sucesso = pstmt.executeUpdate() > 0;

    } catch (SQLException e) {
        System.out.println("Erro atualizar status do exame: " + e.getMessage());
    } finally {
        Banco.closePreparedStatement(pstmt);
        Banco.closeConnection(conn);
    }

    return sucesso;
}

}


	
/*public List<RequisicaoExamesDTO> listarPorPaciente(PacienteVO pacienteVO){
		Connection conn = BancoJTA.getConnectionJTA();
    	Statement stmt = Banco.getStatement(conn);
    	
    	ResultSet resultado = null;
    	List<RequisicaoExamesDTO> listaExames = new ArrayList<>();
    	String query = "SELECT\r\n"
    			+ "    e.idexame AS id,\r\n"
    			+ "    e.numeropedido,\r\n"
    			+ "    u.nome AS medico,\r\n"
    			+ "    e.dataexame\r\n"
    			+ "FROM exame e\r\n"
    			+ "JOIN medico m ON e.idmedico = m.idmedico\r\n"
    			+ "JOIN usuario u ON m.idmedico = u.idusuario\r\n"
    			+ "WHERE e.idpaciente = ?\r\n"
    			+ "ORDER BY e.numeropedido;";
    	
    	try {
			resultado = stmt.executeQuery(query);
			
			while(resultado.next()) {
				RequisicaoExamesDTO examedto = new RequisicaoExamesDTO();
				examedto.setId(resultado.getInt("id"));
	            examedto.setNumeropedido(resultado.getInt("numeropedido"));
	            examedto.setNome(resultado.getString("medico"));
	            examedto.setDate(resultado.getDate("dataexame").toLocalDate());
	            listaExames.add(examedto);
				
			}
		} catch (SQLException erro) {
			System.out.println("Erro ao executar a query do método listar Requisições por Paciente!");
			System.out.println("Erro: " + erro.getMessage());
		} finally {
			Banco.closeResultSet(resultado);
			Banco.closeStatement(stmt);
			Banco.closeConnection(conn);
		}
    	return listaExames;
	}
	
	
	
public List<RequisicaoExamesDTO> listarPorMedico(MedicoVO medicoVO){
	
	Connection conn = BancoJTA.getConnectionJTA();
	Statement stmt = Banco.getStatement(conn);
	
	ResultSet resultado = null;
	List<RequisicaoExamesDTO> listaExames = new ArrayList<>();
	String query = "SELECT"
			+ "    e.idexame AS id,"
			+ "    e.numeropedido,"
			+ "    u.nome AS medico,"
			+ "    e.dataexame"
			+ "FROM exame e\r\n"
			+ "JOIN medico m ON e.idmedico = m.idmedico"
			+ "JOIN usuario u ON m.idmedico = u.idusuario"
			+ "WHERE e.idpaciente ="
			+ "ORDER BY e.numeropedido;";
	
	try {
		resultado = stmt.executeQuery(query);
		while(resultado.next()) {
			RequisicaoExamesDTO examedto = new RequisicaoExamesDTO();
			examedto.setId(resultado.getInt("id"));
            examedto.setNumeropedido(resultado.getInt("numeropedido"));
            examedto.setNome(resultado.getString("medico"));
            examedto.setDate(resultado.getDate("dataexame").toLocalDate());
            listaExames.add(examedto);
			
		}
	} catch (SQLException erro) {
		System.out.println("Erro ao executar a query do método listarpor Médico!");
		System.out.println("Erro: " + erro.getMessage());
	} finally {
		Banco.closeResultSet(resultado);
		Banco.closeStatement(stmt);
		Banco.closeConnection(conn);
	}
	return listaExames;
	}



public List<ExameDTO> listar(int numeroPedido){
		
		Connection conn = Banco.getConnection();
		
	    ResultSet resultado = null;
	    
	    List<ExameDTO> listaExames = new ArrayList<>();

	    String query = "SELECT \r\n"
	    		+ "    e.idexame,\r\n"
	    		+ "    e.idpaciente,\r\n"
	    		+ "    up.nome AS nomePaciente,\r\n"
	    		+ "    e.idmedico,\r\n"
	    		+ "    um.nome AS nomeMedico,\r\n"
	    		+ "    e.idtipoexame,\r\n"
	    		+ "    t.nome AS nomeTipoExame,\r\n"
	    		+ "    e.dataexame,\r\n"
	    		+ "    e.status\r\n"
	    		+ "FROM exame e\r\n"
	    		+ "JOIN paciente p ON e.idpaciente = p.idpaciente\r\n"
	    		+ "JOIN usuario up ON up.idusuario = p.idpaciente\r\n"
	    		+ "JOIN medico m ON e.idmedico = m.idmedico\r\n"
	    		+ "JOIN usuario um ON um.idusuario = m.idmedico\r\n"
	    		+ "JOIN tipo_exame t ON t.idtipoexame = e.idtipoexame\r\n"
	    		+ "WHERE e.numeropedido = ?\r\n"
	    		+ "ORDER BY e.idexame;\r\n";

	    PreparedStatement pstmt = Banco.getPreparedStatement(conn, query);

	    try {
	        pstmt.setInt(1, numeroPedido);
	        resultado = pstmt.executeQuery();

	        while (resultado.next()) {
	            ExameDTO exame = new ExameDTO();

	            exame.setIdExame(resultado.getInt("idexame"));
	            exame.setIdPaciente(resultado.getInt("idpaciente"));
	            exame.setPaciente(resultado.getString("paciente"));
	            exame.setIdMedico(resultado.getInt("idmedico"));
	            exame.setMedico(resultado.getString("medico"));
	            exame.setNumeroPedido(resultado.getInt("numeropedido"));
	            exame.setIdTipoExame(resultado.getInt("idtipoexame"));
	            exame.setNomeExame(resultado.getString("nomeExame"));
	            exame.setDataExame(resultado.getDate("dataexame").toLocalDate());
	            exame.setObservacoes(resultado.getString("observacoes"));

	            String status = resultado.getString("status");
	            exame.setStatus(StatusExame.valueOf(status));

	            int idLaudo = resultado.getInt("idlaudo");
	            if (resultado.wasNull()) {
	                exame.setIdLaudo(0);
	            } else {
	                exame.setIdLaudo(idLaudo);
	            }

	            java.sql.Date dataLaudoSql = resultado.getDate("datalaudo");
	            if (dataLaudoSql != null) {
	                exame.setDataLaudo(dataLaudoSql.toLocalDate());
	            }

	            listaExames.add(exame);
	        }
	    } catch (SQLException erro) {
	        System.out.println("Erro ao executar a query do metodo listar exames por numero do pedido ");
	        System.out.println("Erro: " + erro.getMessage());
	    } finally {
	        Banco.closeResultSet(resultado);
	        Banco.closePreparedStatement(pstmt);
	        Banco.closeConnection(conn);
	    }

	return listaExames;
}

public boolean verificarSeExiste(ExameVO exameVO) {
    Connection conn = Banco.getConnection();
    PreparedStatement pstmt = null;
    ResultSet rs = null;
    boolean existe = false;

    String sql = "SELECT COUNT(*) AS qtd "
               + "FROM exame "
               + "WHERE idpaciente = ? "
               + "AND idmedico = ? "
               + "AND idtipoexame = ? "
               + "AND numeropedido = ?";

    try {
        pstmt = conn.prepareStatement(sql);
        pstmt.setInt(1, exameVO.getIdPaciente());
        pstmt.setInt(2, exameVO.getIdMedico());
        pstmt.setInt(3, exameVO.getIdTipoExame());
        pstmt.setInt(4, exameVO.getNumeroPedido());

        rs = pstmt.executeQuery();

        if (rs.next() && rs.getInt("qtd") > 0) {
            existe = true;
        }

    } catch (SQLException erro) {
        System.out.println("Erro ao verificar se exame existe");
        erro.printStackTrace();
    } finally {
        Banco.closeResultSet(rs);
        Banco.closePreparedStatement(pstmt);
        Banco.closeConnection(conn);
    }

    return existe;
}
public ExameVO cadastrar(ExameVO exameVO) {
    Connection conn = Banco.getConnection();
    PreparedStatement pstmt = null;

    String sql = "INSERT INTO exame "
               + "(idpaciente, idmedico, idtipoexame, numeropedido, dataexame, observacoes, status) "
               + "VALUES (?, ?, ?, ?, ?, ?, ?)";

    try {
        pstmt = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS);

        pstmt.setInt(1, exameVO.getIdPaciente());
        pstmt.setInt(2, exameVO.getIdMedico());
        pstmt.setInt(3, exameVO.getIdTipoExame());
        pstmt.setInt(4, exameVO.getNumeroPedido());
        pstmt.setDate(5, java.sql.Date.valueOf(exameVO.getDataExame()));
        pstmt.setString(6, exameVO.getObservacoes());
        pstmt.setString(7, exameVO.getStatus().toString());

        pstmt.execute();

        ResultSet keys = pstmt.getGeneratedKeys();
        if (keys.next()) {
            exameVO.setIdExame(keys.getInt(1));
        }

    } catch (SQLException erro) {
        System.out.println("Erro ao cadastrar exame");
        System.out.println("Erro: " + erro.getMessage());
    } finally {
        Banco.closePreparedStatement(pstmt);
        Banco.closeConnection(conn);
    }

    return exameVO;
}

public boolean atualizar(ExameVO exameVO) {
    Connection conn = Banco.getConnection();
    PreparedStatement pstmt = null;
    boolean atualizou = false;

    String sql = "UPDATE exame SET "
               + "idpaciente = ?, idmedico = ?, idtipoexame = ?, "
               + "numeropedido = ?, dataexame = ?, observacoes = ?, status = ? "
               + "WHERE idexame = ?";

    try {
        pstmt = conn.prepareStatement(sql);

        pstmt.setInt(1, exameVO.getIdPaciente());
        pstmt.setInt(2, exameVO.getIdMedico());
        pstmt.setInt(3, exameVO.getIdTipoExame());
        pstmt.setInt(4, exameVO.getNumeroPedido());
        pstmt.setDate(5, java.sql.Date.valueOf(exameVO.getDataExame()));
        pstmt.setString(6, exameVO.getObservacoes());
        pstmt.setString(7, exameVO.getStatus().toString());
        pstmt.setInt(8, exameVO.getIdExame());

        atualizou = pstmt.executeUpdate() > 0;

    } catch (SQLException erro) {
        System.out.println("Erro ao atualizar exame");
        System.out.println("Erro: " + erro.getMessage());
    } finally {
        Banco.closePreparedStatement(pstmt);
        Banco.closeConnection(conn);
    }

    return atualizou;
}
public boolean excluir(int idExame) {
    Connection conn = Banco.getConnection();
    PreparedStatement pstmt = null;
    boolean excluiu = false;

    String sql = "DELETE FROM exame WHERE idexame = ? AND status = 'PENDENTE'";

    try {
        pstmt = conn.prepareStatement(sql);
        pstmt.setInt(1, idExame);
        excluiu = pstmt.executeUpdate() > 0;

    } catch (SQLException erro) {
        System.out.println("Erro ao excluir exame");
        System.out.println("Erro: " + erro.getMessage());
    } finally {
        Banco.closePreparedStatement(pstmt);
        Banco.closeConnection(conn);
    }

    return excluiu;
}


 
}*/
