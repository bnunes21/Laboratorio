const formulario = document.querySelector('[data-formulario]') //pega o elemento do html 

formulario.addEventListener('submit', (evento)=> { // 
    //addEventListener indica que quando acontecer um evento execute tal função
    // no caso é o submit que indica no html sumit - ENTRAR 

    evento.preventDefault(); //aqui ele impede de eu acessar sem login ou seja ele não atualiza a pagina

    // esse trecho que esta em baixo captura o login e a senha 
    //e depois salva o login e senha em (usuario)
    let usuario = { // o let usuário só existe dentro desse código pq o let só pode existir dentro de um unico bloco
        // se existisse outro let, daria problema
        "login": document.getElementById('login').value,
        "senha": document.getElementById('senha').value
    }
    realizarLogin(usuario); // o login e a senha estão salvos aqui em usuário
});

//aqui chama o usuario, melhor falando, ela recebe um parametro que é o usuario

async function realizarLogin(usuario) {  // async permite executar funções em diferentes momentos 

    //essa etapa monta o objeto que é um  post, então ele envia os dados.
    // que no caso é o login e a senha.
   //  aqui eu indico ao servidor que estou enviando um json headers:{"Content-type": "application/json"},
  //  transforma em texto body: JSON.stringify({ no caso vira o login e senha com os nomes verdadeiros

   let options = { // objeto java chamado options 
        method: "POST", // enviando um post para o javacontroller 
        headers:{"Content-type": "application/json"},//aqui eu aviso ao servidor que estou enviando um json
        // e o header é obrigadotio quando se tem um json

        body: JSON.stringify({
            login: usuario.login,
            senha: usuario.senha
        })
    }; // esse bloco todo envia os dados de login e senha para o servidor 

    // aqui eu envio ao servidor o meu usuario o options que ta indo foi transformado em texto 
    //no bloco de codigo anterior 
    //await espera a resposta do servidor 

    const usuarioJson= await fetch('http://localhost:8080/laboratorio/rest/usuario/logar', options)
    
    const usuarioLogado= await usuarioJson.json(); // aqui eu transformo a resposta em objeto 

    // o if verifica se o usuario enviado esta cadastrado, se ele estiver cadastrado ele sai e vai para o else
        // informando que o login ou senha estão incorretos 

    if(usuarioLogado.idUsuario != 0){ // aqui ele verifica as condições de acesso ser for 
        
// o sessionStorage é um lugar no navegador que guarda os dados temporariamente
// enquanto o usuário esta com a pagina aberta
//json.stringify converte o objeto usuarioLogado em texto 
        sessionStorage.setItem('usuarioLogado', JSON.stringify(usuarioLogado)); //salva o usuario logado

        // aqui o if verifica se o usuário logado é um paciente, medico ou funcionário 
        // 
        if(usuarioLogado.perfil == 'PACIENTE'){
            window.location.href = './modules/paciente.html';
        } else if (usuarioLogado.perfil =='MEDICO'){
            window.location.href = './modules/medico.html';
        } else{
            window.location.href = './modules/funcionario.html';
    }    
}else { //se a senha for errado, ele cai direto aqui 
    alert("Login ou senha incorretos ");
    formulario.reset(); // se o login falhar eu reseto a pagina 
}
}
