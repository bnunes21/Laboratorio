package model.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

import model.vo.LaudoVO;

public class LaudoDAO {


    public boolean verificarLaudo(LaudoVO laudoVO) {
        Connection conn = Banco.getConnection();
        Statement stmt = Banco.getStatement(conn);
        ResultSet resultado = null;
        boolean retorno = false;

        String query = "SELECT idlaudo FROM laudo WHERE idexame = " + laudoVO.getIdExame();

        try {
            resultado = stmt.executeQuery(query);
            if (resultado.next()) {
                retorno = true;
            }
        } catch (SQLException erro) {
            System.out.println("Erro ao verificar Laudo! " + erro.getMessage());
        } finally {
            Banco.closeResultSet(resultado);
            Banco.closeStatement(stmt);
            Banco.closeConnection(conn);
        }

        return retorno;
    }

   
    public LaudoVO cadastrarLaudoDAO(LaudoVO laudoVO) {
        String query = "INSERT INTO laudo (idexame, arquivo, datalaudo) VALUES (?, ?, ?)";
        Connection conn = Banco.getConnection();
        PreparedStatement pstmt = Banco.getPreparedStatementWithPk(conn, query);
        try {
            pstmt.setInt(1, laudoVO.getIdExame());
            pstmt.setBytes(2, laudoVO.getArquivo());
            pstmt.setObject(3, laudoVO.getDataLaudo());

            pstmt.execute();

            ResultSet resultado = pstmt.getGeneratedKeys();
            if (resultado.next()) {
                laudoVO.setIdLaudo(resultado.getInt(1));
            }
        } catch (SQLException erro) {
            System.out.println("Erro ao cadastrar Laudo!" + erro.getMessage());
        } finally {
            Banco.closeStatement(pstmt);
            Banco.closeConnection(conn);
        }

        return laudoVO;
    }
 
    public ArrayList<LaudoVO> consultarTodosLaudosDAO() {

        Connection conn = Banco.getConnection();
        Statement stmt = Banco.getStatement(conn);
        ResultSet resultado = null;

        ArrayList<LaudoVO> listaLaudos = new ArrayList<>();

        String query = "SELECT idlaudo, idexame, arquivo, datalaudo FROM laudo";

        try {
            resultado = stmt.executeQuery(query);

            while (resultado.next()) {
                LaudoVO laudo = new LaudoVO();
                laudo.setIdLaudo(resultado.getInt(1));
                laudo.setIdExame(resultado.getInt(2));
                laudo.setArquivo(resultado.getBytes(3));

                String data = resultado.getString(4);
                if (data != null) {
                    laudo.setDataLaudo(LocalDate.parse(data, DateTimeFormatter.ofPattern("yyyy-MM-dd")));
                }

                listaLaudos.add(laudo);
            }

        } catch (SQLException erro) {
            System.out.println("Erro ao consultar Laudos!" + erro.getMessage());
        } finally {
            Banco.closeResultSet(resultado);
            Banco.closeStatement(stmt);
            Banco.closeConnection(conn);
        }

        return listaLaudos;
    }

    public boolean atualizarLaudoDAO(LaudoVO laudoVO) {

        boolean retorno = false;
        Connection conn = Banco.getConnection();
        PreparedStatement pstmt = null;
        
        String query = "";
        try {
            if (laudoVO.getArquivo() != null && laudoVO.getArquivo().length > 0) {
               query = "UPDATE laudo SET arquivo = ?, datalaudo = ? WHERE idlaudo = ?";
                pstmt = Banco.getPreparedStatement(conn, query);
                pstmt.setBytes(1, laudoVO.getArquivo());
                pstmt.setObject(2, laudoVO.getDataLaudo());
                pstmt.setInt(3, laudoVO.getIdLaudo());

            } else {
                query = "UPDATE laudo SET datalaudo = ? WHERE idlaudo = ?";
                pstmt = Banco.getPreparedStatement(conn, query);
                pstmt.setObject(1, laudoVO.getDataLaudo());
                pstmt.setInt(2, laudoVO.getIdLaudo());
            }

            int linhasAfetadas = pstmt.executeUpdate();
            retorno = linhasAfetadas > 0;

        } catch (SQLException erro) {
            System.out.println("Erro ao atualizar Laudo! " + erro.getMessage());
        } finally {
            Banco.closeStatement(pstmt);
            Banco.closeConnection(conn);
        }

        return retorno;
    }
    public LaudoVO buscarPorExame(int idExame) {

        String sql = "SELECT idlaudo, idexame, arquivo, datalaudo FROM laudo WHERE idexame = ?";

        Connection conn = Banco.getConnection();
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        LaudoVO laudo = null;

        try {
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, idExame);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                laudo = new LaudoVO();
                laudo.setIdLaudo(rs.getInt("idlaudo"));
                laudo.setIdExame(rs.getInt("idexame"));
                laudo.setArquivo(rs.getBytes("arquivo"));

                java.sql.Date data = rs.getDate("datalaudo");
                if (data != null) {
                    laudo.setDataLaudo(data.toLocalDate());
                }
            }

        } catch (SQLException e) {
            System.out.println("Erro ao buscar laudo por exame: " + e.getMessage());
        } finally {
            Banco.closeResultSet(rs);
            Banco.closePreparedStatement(pstmt);
            Banco.closeConnection(conn);
        }

        return laudo;
    }
}