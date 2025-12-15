
const usuarioLogado = JSON.parse(sessionStorage.getItem("usuarioLogado"));

if (!usuarioLogado || usuarioLogado.perfil !== "PACIENTE") {
    alert("Acesso não permitido.");
    window.location.href = "../index.html";
}

carregarDadosPaciente();

async function carregarDadosPaciente() {

    const url = `http://localhost:8080/laboratorio/rest/paciente/buscar/${usuarioLogado.idUsuario}`;

    try {
        const resposta = await fetch(url);

        if (!resposta.ok) {
            throw new Error("Erro ao buscar dados.");
        }

        const paciente = await resposta.json();

        preencherFormulario(paciente);

    } catch (erro) {
        console.error(erro);
        alert("Erro ao carregar seus dados.");
    }
}

function preencherFormulario(paciente) {

    document.getElementById("nome").value = paciente.nome;
    document.getElementById("cpf").value = paciente.cpf;
    document.getElementById("email").value = paciente.email;
    document.getElementById("perfil").value = paciente.perfil;
    document.getElementById("login").value = paciente.login;
    document.getElementById("senha").value = paciente.senha;

    document.getElementById("cpf").disabled = true;
    document.getElementById("perfil").disabled=true;

    if (paciente.perfil === "PACIENTE") {
        document.getElementById("grupoNascimento").classList.remove("oculto");
        document.getElementById("datanascimento").value = paciente.dataNascimento;
    }
}

document.querySelector("form").addEventListener("submit", function (e) {
    e.preventDefault();

    let pacienteAtualizado = {
        idUsuario: usuarioLogado.idUsuario,   // IMPORTANTE
        nome: document.getElementById("nome").value,
        cpf: document.getElementById("cpf").value,   // mesmo bloqueado, vai no JSON
        email: document.getElementById("email").value,
        perfil: document.getElementById("perfil").value,
        login: document.getElementById("login").value,
        senha: document.getElementById("senha").value,
        dataNascimento: document.getElementById("datanascimento").value
    };

    atualizarPaciente(pacienteAtualizado);
});


async function atualizarPaciente(paciente) {

    const url = "http://localhost:8080/laboratorio/rest/paciente/atualizar";

    let options = {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(paciente)
    };

    try {
        const resposta = await fetch(url, options);

        if (!resposta.ok) {
            alert("Erro ao atualizar!");
            return;
        }

        const sucesso = await resposta.json();

        if (sucesso) {
            alert("Dados atualizados com sucesso!");
        } else {
            alert("Nenhuma alteração realizada.");
        }

    } catch (erro) {
        console.error(erro);
        alert("Erro inesperado ao atualizar.");
    }
}

/*
const params = new URLSearchParams(window.location.search);
const numeroPedido = params.get("pedido");

const tbody = document.getElementById("tbody-exames");

const usuario = JSON.parse(sessionStorage.getItem("usuarioLogado"));

// segurança
if (!usuario || usuario.perfil !== "PACIENTE") {
    alert("Acesso não permitido.");
    window.location.href = "../index.html";
}

carregarDadosPaciente();


async function buscarDadosPaciente() {
    let atributos ={}
    let options = {
        method: "GET"
    };
    const response = await fetch ( 'http://localhost:8080/laboratorio/rest/funcionario/buscar/${usuarioLogado.idUsuario}');

    if(response.status === 404){
        alert("Nenhuma pessoa encontrada.");
        return ''; 
    }
    const formData = await response.formData();

    const pessoasMap = {};
    for()

    
}
*/
