const formulario = document.querySelector('[data-formulario]');//da acesso a toda parte de cadastro dentro do form 

const perfilSeleciondo = document.getElementById('perfil'); // pega todo o perfil dentro de id='perfil'
const grupoNascimento = document.getElementById('grupoNascimento');// data de nascimento
const grupoEspecialidade = document.getElementById('grupoEspecialidade'); // especialidade do medico
const grupoCRM = document.getElementById('grupoCRM');//do medico
const grupoMatricula = document.getElementById('grupoMatricula');//do funcionario
const grupoCargo = document.getElementById('grupoCargo'); // o cargo do funcionario 
// o bloco anterior pega o perfil e cria as constantes para utilizar depois no restante do doc.javascript
// eles estão ocultos dentro do html tem um grupo chamado oculto 

perfilSeleciondo.value = ""; // perfil selecionado vazio 
perfilSeleciondo.addEventListener('change', ()=>{ // quando tem um envento de change/ mudança o cadastro se adequa 
                                            // ao perfil selecionado, sendo ele medico, paciente ou funcionario.

    grupoNascimento.classList.add('oculto');
    grupoEspecialidade.classList.add('oculto');
    grupoCRM.classList.add('oculto');
    grupoMatricula.classList.add('oculto');
    grupoCargo.classList.add('oculto');

    if(perfilSeleciondo.value=== 'PACIENTE'){  // se for paciente mostra apenas o campo de nascimento 
        // o classlist.remove = remover o oculto = a tornar visivel 
        grupoNascimento.classList.remove('oculto');

    } else if(perfilSeleciondo.value ==='MEDICO'){ // a mesma ideia para o médico 
        grupoEspecialidade.classList.remove('oculto');
        grupoCRM.classList.remove('oculto');
        
    } else if(perfilSeleciondo.value === 'FUNCIONARIO'){ // a mesma ideia para funcionario 
        grupoMatricula.classList.remove('oculto');
        grupoCargo.classList.remove('oculto');
    }
});

formulario.addEventListener('submit', (evento)=>{ // executa uma função quando existir algum evento em submit
    evento.preventDefault();
    let usuario = {
        'nome' : document.getElementById('nome').value,
        'cpf':document.getElementById('cpf').value,
        'email' : document.getElementById('email').value,
        'perfil': document.getElementById('perfil').value,
        'login' : document.getElementById('login').value,
        'senha' : document.getElementById('senha').value
    } // dentro do objeto usuario tem todos esses dados já primariamente 
    // e na sequencia o script verifica se for paciente adiciona tal dado, medico tal dado, e assim por diante.
    if(document.getElementById('perfil').value === 'PACIENTE'){
        usuario.dataNascimento = document.getElementById('datanascimento').value;

    } else if (document.getElementById('perfil').value === 'MEDICO') {
        usuario.especialidade = document.getElementById('especialidade').value;
        usuario.crm = document.getElementById('crm').value;

    } else if (document.getElementById('perfil').value === 'FUNCIONARIO'){
        usuario.matricula = document.getElementById('matricula').value;
        usuario.cargo = document.getElementById('cargo').value;
    }

    realizarCadastro(usuario); 
});

// validação do e-mail 
function validateEmailInput() {
const emailInput = document.getElementById('email').value;
const feedbackElement = document.getElementById('emailFeedback');
const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

if (emailRegex.test(emailInput)) {
    feedbackElement.textContent = ""; // Email is valid
} else {
    feedbackElement.textContent = "Por favor, insira um formato de e-mail válido.";
}
}

// aqui eu chamo o realizar cadastro passando o usuário 
async function realizarCadastro(usuario){
    let url;
    let corpo;
    // as duas variaveis url e corpo são declaradas e depois utilizadas dentro os ifs 

    if(usuario.perfil === 'PACIENTE'){ // se for tal envia o cadastrar para tal controller fazer todo o processo 
        url = 'http://localhost:8080/laboratorio/rest/paciente/cadastrar'
        corpo = JSON.stringify({
            nome: usuario.nome,
            cpf: usuario.cpf,
            email: usuario.email,
            perfil: usuario.perfil,
            dataNascimento: usuario.dataNascimento,
            login: usuario.login,
            senha: usuario.senha
        });

    } else if(usuario.perfil === 'MEDICO'){ 
          url = 'http://localhost:8080/laboratorio/rest/medico/cadastrar'
        corpo = JSON.stringify({
            nome: usuario.nome,
            cpf: usuario.cpf,
            email: usuario.email,
            perfil: usuario.perfil,
            especialidade: usuario.especialidade,
            crm : usuario.crm,
            login: usuario.login,
            senha: usuario.senha

        });
    } else {  
            url = 'http://localhost:8080/laboratorio/rest/funcionario/cadastrar';
            corpo = JSON.stringify({
            nome: usuario.nome,
            cpf: usuario.cpf,
            email: usuario.email,
            perfil: usuario.perfil,
            matricula: usuario.matricula,
            cargo: usuario.cargo,
            login: usuario.login,
            senha: usuario.senha
        });
    }
// define o tipo 
    let options = {
    method: 'POST',
    headers: {'Content-type': 'application/json'},
    body: corpo
    };

    const usuarioJson = await fetch(url, options); // envia a url dentro dos ifs e else 
    const usuarioCadastrado = await usuarioJson.json(); // converte o usuario em json

    if(usuarioCadastrado.idUsuario > 0){
        alert('Usuário cadastrado com sucesso !');
        formulario.reset();
        window.location.href = '../index.html';
    } 
    else if (usuarioCadastrado.idUsuario ===-1){
        alert("Usuário já cadastrado!")
    }
    else {
        alert('Problema ao cadastrar o usuário !');
    }

    // os if anterior verifica se deu boa o envio, dando certo o usuário esta cadastrado no servidor
    // assim ele pode ser utilizado no login 
}






    
