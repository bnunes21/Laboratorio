
	package model.bo;

	import java.util.List;

	import model.dao.ExameDAO;
	import model.dto.ExameDTO;
	import model.dto.RequisicaoExamesDTO;
	import model.enums.Perfil;
	import model.enums.StatusExame;
	import model.vo.ExameVO;
	import model.vo.FuncionarioVO;
	import model.vo.MedicoVO;
	import model.vo.PacienteVO;

	public class ExameBO {

	    private ExameDAO exameDAO = new ExameDAO();

	    //verifica se é funcionario 
	    private boolean isFuncionario(Perfil perfil) {
	        return perfil == Perfil.FUNCIONARIO;
	    }

	   // cadastra o exame
	    
	   public ExameVO cadastrar(ExameVO exameVO, FuncionarioVO funcionarioVO) {

	        if (!isFuncionario(funcionarioVO.getPerfil())) {
	            System.out.println("Apenas funcionários podem cadastrar exames.");
	            return null;
	        }

	        if (exameDAO.verificarSeExiste(exameVO)) {
	            System.out.println("Exame já cadastrado para este paciente/médico/tipo de exame/pedido.");
	            return null;
	        }

	        // Todo exame começa como PENDENTE
	        exameVO.setStatus(StatusExame.PENDENTE);

	        return exameDAO.cadastrar(exameVO);
	    }

	    //atualizar
	    public boolean atualizar(ExameVO exameVO, FuncionarioVO funcionarioVO) {

	        if (!isFuncionario(funcionarioVO.getPerfil())) {
	            System.out.println("Apenas funcionários podem atualizar exames.");
	            return false;
	        }

	        return exameDAO.atualizar(exameVO);
	    }

	    // excluir
	    public boolean excluir(int idExame, FuncionarioVO funcionario) {

	        if (!isFuncionario(funcionario.getPerfil())) {
	            System.out.println("Apenas funcionários podem excluir exames.");
	            return false;
	        }
	        ExameVO exameVO = new ExameVO();
	        exameVO.setIdExame(idExame);
	        
	        return exameDAO.excluirExameDAO(exameVO);
	    }

	    //listagem de req por paciente
	    public List<RequisicaoExamesDTO> listarRequisicoesPorPaciente(PacienteVO pacienteVO) {
	        return exameDAO.listarPorPaciente(pacienteVO);
	    }

	    //listagem de req por medico

	    public List<RequisicaoExamesDTO> listarRequisicoesPorMedico(MedicoVO medicoVO) {
	        return exameDAO.listarPorMedico(medicoVO);
	    }

	    //listagem de req por numero pedido

	    public List<ExameDTO> listarExamesPorNumeroPedido(int numeroPedido) {
	        return exameDAO.listar(numeroPedido);
	    }
	}

	

/*    private ExameDAO exameDAO = new ExameDAO();

    // LISTAR REQUISIÇÕES DO PACIENTE
    public List<RequisicaoExamesDTO> listarRequisicoesPorPaciente(PacienteVO paciente) {
        return exameDAO.listarPorPaciente(paciente);
    }

    // LISTAR REQUISIÇÕES DO MÉDICO
    public List<RequisicaoExamesDTO> listarRequisicoesPorMedico(MedicoVO medico) {
        return exameDAO.listarPorMedico(medico);
    }

    // LISTAR EXAMES DE UMA REQUISIÇÃO
    public List<ExameDTO> listarExamesPorNumeroPedido(int numeroPedido) {
        return exameDAO.listar(numeroPedido);
    }


 
    // MÉTODOS NOVOS — Regras do Projeto.docx
    // ============================================================

    /**
     * Cadastrar exame
     * Regras:
     * ✔ Apenas funcionário pode cadastrar (controller valida)
     * ✔ Validar se já existe exame igual
     * ✔ Status inicial = PENDENTE
     
    public ExameVO cadastrar(ExameVO exameVO) {

        // Verifica duplicação
        if (exameDAO.verificarSeExiste(exameVO)) {
            throw new RuntimeException("Exame já cadastrado para este paciente.");
        }

        // Define status inicial obrigatório
        exameVO.setStatus(StatusExame.PENDENTE);

        // Envia ao DAO
        return exameDAO.cadastrar(exameVO);
    }

    /**
     * Atualizar exame
     * Regras:
     * ✔ Apenas funcionário pode atualizar
     * ✔ Exame PRONTO não pode ser alterado
     
    public boolean atualizar(ExameVO exameVO) {

        if (exameVO.getStatus() == StatusExame.PRONTO) {
            throw new RuntimeException("Exames com laudo PRONTO não podem ser editados.");
        }

        return exameDAO.atualizar(exameVO);
    }

    /**
     * Excluir exame
     * Regras:
     * ✔ Somente PENDENTE pode excluir
     * ✔ Se tiver laudo, não pode excluir
     
    public boolean excluir(int idExame, StatusExame status) {

        if (status != StatusExame.PENDENTE) {
            throw new RuntimeException("Somente exames pendentes podem ser excluídos.");
        }

        return exameDAO.excluir(idExame);
    }

}*/