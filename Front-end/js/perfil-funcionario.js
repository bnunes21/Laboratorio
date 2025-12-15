// usuario logado e verificação
const usuarioLogado = JSON.parse(sessionStorage.getItem("usuarioLogado"));

if (!usuarioLogado || usuarioLogado.perfil !== "FUNCIONARIO") {
    alert("Acesso não permitido.");
    window.location.href = "../index.html";
}

// carrega automaticamente ao abrir 
carregarDadosFuncionario();

async function carregarDadosFuncionario() {

    const url = `http://localhost:8080/laboratorio/rest/funcionario/buscar/${usuarioLogado.idUsuario}`;

    try {
        const resposta = await fetch(url);

        if (!resposta.ok) {
            throw new Error("Erro ao buscar dados.");
        }

        const funcionario = await resposta.json();
        preencherFormulario(funcionario);

    } catch (erro) {
        console.error(erro);
        alert("Erro ao carregar dados do funcionário.");
    }
}

function preencherFormulario(func) {

    document.getElementById("nome").value = func.nome;
    document.getElementById("cpf").value = func.cpf;
    document.getElementById("email").value = func.email;
    document.getElementById("perfil").value = func.perfil;
    document.getElementById("login").value = func.login;
    document.getElementById("senha").value = func.senha;

    document.getElementById("cpf").disabled = true;
    document.getElementById("perfil").disabled = true;

    // dados especificos de funcionario
    document.getElementById("grupoMatricula").classList.remove("oculto");
    document.getElementById("matricula").value = func.matricula;

    document.getElementById("grupoCargo").classList.remove("oculto");
    document.getElementById("cargo").value = func.cargo;
}

// atualizar
document.querySelector("form").addEventListener("submit", function (e) {
    e.preventDefault();

    let funcionarioAtualizado = {
        idUsuario: usuarioLogado.idUsuario,
        nome: document.getElementById("nome").value,
        cpf: document.getElementById("cpf").value,
        email: document.getElementById("email").value,
        perfil: document.getElementById("perfil").value,
        login: document.getElementById("login").value,
        senha: document.getElementById("senha").value,
        matricula: document.getElementById("matricula").value,
        cargo: document.getElementById("cargo").value
    };

    atualizarFuncionario(funcionarioAtualizado);
});

async function atualizarFuncionario(func) {

    const url = "http://localhost:8080/laboratorio/rest/funcionario/atualizar";

    let options = {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(func)
    };

    try {
        const resposta = await fetch(url, options);

        if (!resposta.ok) {
            alert("Erro ao atualizar dados do funcionário!");
            return;
        }

        const json = await resposta.json();

        if (json.sucesso) {
            alert("Dados atualizados com sucesso!");
        } else {
            alert("Nenhuma alteração realizada.");
        }

    } catch (erro) {
        console.error(erro);
        alert("Erro inesperado ao atualizar.");
    }
}
