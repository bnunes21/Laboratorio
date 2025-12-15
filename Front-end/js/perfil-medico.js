// eu pego o usuario logado do session storage que esta temporariamente no navegador  
// la ele já direcionou o medico para a sua pagina 
const usuarioLogado = JSON.parse(sessionStorage.getItem("usuarioLogado"));

// e nesse if é feita a verificação se o usuario que foi logado não for o medico 
// ele envia um alerta na tela de acesso não permetido

if (!usuarioLogado || usuarioLogado.perfil !== "MEDICO") {
    alert("Acesso não permitido.");
    window.location.href = "../index.html";
}

// CARREGAR AO ABRIR A PÁGINA
carregarDadosMedico();

// ele carrega os dados do medico 



async function carregarDadosMedico() { // aqui definimos uma função assincrona que pode usaer o await e esperar os dados trabalharem 


    // essa url busca os dados no caso ele envia como parametro o usuarioLogado que é o medico e o idusuario que é o numero de id

    const url = `http://localhost:8080/laboratorio/rest/medico/buscar/${usuarioLogado.idUsuario}`; 
// o sifrão funciona com crases 
// poderia usar aspas duplas e colocar +usuarioLogado.isUsuario tecnicamente é quase a mesma coisa 
    try {
        const resposta = await fetch(url); //o fetch devolve a resposta do servidor 
// então precisa de uma segunda verificação que no caso é o !resposta.ok
        if (!resposta.ok) { 
            throw new Error("Erro ao buscar dados.");
        }

        const medico = await resposta.json(); // constante medico esperando a resposta.json
        preencherFormulario(medico); // e ai ele vai preencher os dados do medico encontrados la no servidor

    } catch (erro) {
        console.error(erro);
        alert("Erro ao carregar seus dados.");
    }
}

function preencherFormulario(medico) { // preenche os dados automaticamente lá no campo que era cadastro
    // agora virando um atualizar

    document.getElementById("nome").value = medico.nome;
    document.getElementById("cpf").value = medico.cpf;    
    document.getElementById("email").value = medico.email;
    document.getElementById("perfil").value = medico.perfil;
    document.getElementById("login").value = medico.login;
    document.getElementById("senha").value = medico.senha;

// disabled bloqueia o campo cpf e perfil 
    document.getElementById("cpf").disabled = true;
    document.getElementById("perfil").disabled = true;

// removemos o oculto deixamos visivel 
    if (medico.perfil === "MEDICO") {
        document.getElementById("grupoEspecialidade").classList.remove("oculto");
        document.getElementById("especialidade").value = medico.especialidade;

        document.getElementById("grupoCRM").classList.remove("oculto");
        document.getElementById("crm").value = medico.crm;
    }
}

//ATUALIZAR 

document.querySelector("form").addEventListener("submit", function (e) { // mesma logica do cadastrar 
    e.preventDefault();

    let medicoAtualizado = {
        idUsuario: usuarioLogado.idUsuario,
        nome: document.getElementById("nome").value,
        cpf: document.getElementById("cpf").value,
        email: document.getElementById("email").value,
        perfil: document.getElementById("perfil").value,
        login: document.getElementById("login").value,
        senha: document.getElementById("senha").value,
        especialidade: document.getElementById("especialidade").value,
        crm: document.getElementById("crm").value
    }; // todas essas infos vão no objeto medicoAtualizado

    atualizarMedico(medicoAtualizado); // que é informada aqui 
});

async function atualizarMedico(medico) { // e recebida aqui uma função assincrona com funções funcionando 
    // em tempos diferentes 

    const url = "http://localhost:8080/laboratorio/rest/medico/atualizar"; // caminho no java controller 
    
// envia o metodo que é o mesmo do cadastrar 
    let options = {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(medico)
    };

    try { // ele tenta o servidor e envia o objeto declarado options 
        // o options carrega um comando post, do medico uma aplicação json 

        const resposta = await fetch(url, options); // espero a resposta 

        // veririfica se deu boa 
        if (!resposta.ok) {
            alert("Erro ao atualizar dados do médico!");
            return;
        }

        const sucesso = await resposta.json();
        // se ele receber a resposta sucesso que vem la do back 
        if (sucesso) {
            alert("Dados atualizados com sucesso!");
        } else {
            alert("Nenhuma alteração realizada.");
        }
// se der ruim cai aqui 
    } catch (erro) {
        console.error(erro);
        alert("Erro inesperado ao atualizar.");
    }
}
