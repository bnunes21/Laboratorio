package model.bo;

import java.io.ByteArrayOutputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

import org.eclipse.parsson.JsonUtil;
import org.glassfish.jersey.media.multipart.FormDataContentDisposition;

import com.fasterxml.jackson.databind.ObjectMapper;

import model.dao.ExameDAO;
import model.dao.LaudoDAO;
import model.enums.Perfil;
import model.enums.StatusExame;
import model.vo.ExameVO;
import model.vo.FuncionarioVO;
import model.vo.LaudoVO;
import model.vo.MedicoVO;
import model.vo.PacienteVO;

public class LaudoBO {
	private LaudoDAO laudoDAO = new LaudoDAO();
    private ExameDAO exameDAO = new ExameDAO();
    

	private byte[] converterByteParaArray(InputStream inputStream) throws IOException{
		ByteArrayOutputStream buffer = new ByteArrayOutputStream();
		int read =0;
		byte[] dados = new byte[1024];
		while((read = inputStream.read(dados, 0, dados.length))!=  -1) {
			buffer.write(dados, 0, read);
		}
		buffer.flush();
		return buffer.toByteArray();
	}
	
	
	public LaudoVO cadastrarLaudoBO(InputStream laudoInputStream, InputStream fileInputStream,
			FormDataContentDisposition fileMetaData) {
		LaudoDAO laudoDAO = new LaudoDAO();
		LaudoVO laudoVO = null;
		try {
			byte[] arquivo = this.converterByteParaArray(fileInputStream);
			
			String laudoJSON = new String(this.converterByteParaArray(laudoInputStream), StandardCharsets.UTF_8);
			
			ObjectMapper objectMapper = new ObjectMapper();
			objectMapper.findAndRegisterModules();
			laudoVO = objectMapper.readValue(laudoJSON, LaudoVO.class);
			laudoVO.setArquivo(arquivo);
			
			if(laudoDAO.verificarLaudo(laudoVO)) {
				System.out.println("Laudo já cadastrado no banco de dados!");
			}else {
				laudoVO = laudoDAO.cadastrarLaudoDAO(laudoVO);
			}
			ExameDAO exameDAO = new ExameDAO();

		ExameVO exame = exameDAO.buscarPorId(laudoVO.getIdExame());

			if (exame != null) {
			    exame.setStatus(StatusExame.PRONTO); 
			    exameDAO.atualizarStatus(exame);    
			}
			
		}catch (FileNotFoundException erro) {
			System.out.println(erro);
		}catch (IOException e) {
			e.printStackTrace();
		}		
		return laudoVO;
	}

	public boolean atualizarLaudoBO(InputStream laudoInputStream, InputStream fileInputStream, FormDataContentDisposition fileMetaData) {
	boolean resultado = false;
	LaudoDAO laudoDAO = new LaudoDAO();
	LaudoVO laudoVO = null;
		try {
			byte[] arquivo = null;
			if(fileInputStream != null) {
				arquivo = this.converterByteParaArray(fileInputStream);
			}
			
			String laudoJSON = new String(this.converterByteParaArray(laudoInputStream), StandardCharsets.UTF_8);
			
			ObjectMapper objectMapper = new ObjectMapper();
			objectMapper.findAndRegisterModules();
			laudoVO = objectMapper.readValue(laudoJSON, LaudoVO.class);
			if (arquivo != null && arquivo.length > 0) {
			    laudoVO.setArquivo(arquivo);
			}
			//if(arquivo.length>0) {
		//		laudoVO.setArquivo(arquivo);
		//	}
			if(laudoDAO.verificarLaudo(laudoVO)) {
				resultado = laudoDAO.atualizarLaudoDAO(laudoVO);
			}else {
				System.out.println("Laudo não consta na base de dados!");
			}
		}catch (FileNotFoundException erro) {
			System.out.println(erro);
		} catch (IOException e) {
			e.printStackTrace();
		}
		return resultado;
	}

	public LaudoVO buscarLaudoParaDownload(int idExame, Perfil perfil, int idUsuario) {
		
		  LaudoVO laudo = laudoDAO.buscarPorExame(idExame);

	        if (laudo == null) {
	            throw new RuntimeException("Laudo não encontrado.");
	        }

	        ExameVO exame = exameDAO.buscarPorId(idExame);

	        switch (perfil) {

	            case FUNCIONARIO:
	                return laudo;

	            case PACIENTE:
	                if (exame.getIdPaciente() == idUsuario) {
	                    return laudo;
	                }
	                throw new RuntimeException("Paciente não autorizado.");

	            case MEDICO:
	                if (exame.getIdMedico() == idUsuario) {
	                    return laudo;
	                }
	                throw new RuntimeException("Médico não autorizado.");

	            default:
	                throw new RuntimeException("Perfil inválido.");
	        }
	    }
	
	public LaudoVO buscarPorExame(int idExame) {
	    return laudoDAO.buscarPorExame(idExame);
	}

	}


