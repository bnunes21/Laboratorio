
const form = document.querySelector('#formulario'); // acesso ao formulario


const limparTela = document.querySelector('#limpar_tela'); // limpa a tela primeiro botão 
const limparCadastro = document.querySelector('#limpar'); // limpar cadastro, preciso ajustar 
const exibir = document.querySelector('#exibir'); // ocultar e exibir
const principal = document.querySelector('.principal'); // divisão inteira que pega o laudo e exame

const inputFile = document.getElementById('arquivoLaudo'); // o arquivo do laudo 
const fileName = document.getElementById('nome-arquivo'); // nome do arquivo 
 
const inputNumeroPedido = document.querySelector("#numeroPedido"); // numero do pedido 
const gravar = document.getElementById('gravar'); // gravar cadastrar 
const pesquisar = document.querySelector("#pesquisar"); // botão de pesquisa 

const inputIdPaciente = document.querySelector("#idPaciente"); // id do paciente 
const inputIdMedico = document.querySelector("#idMedico");// id do medico 
const inputIdTipoExame = document.querySelector("#idTipoExame"); // o tipo de exame por numero 
const inputDataExame = document.querySelector("#dataExame"); // a data do exame 
const inputObservacoes = document.querySelector("#observacoes"); // observações referente ao exame

const inputStatusLaudo = document.querySelector("#statusLaudo"); // o status do laudo 
const inputIdLaudo = document.querySelector("#idLaudo"); // o id do laudo 
const inputDataLaudo = document.querySelector("#dataLaudo"); // data do laudo 

const tbody = document.querySelector("#tbody"); // corpo do html que vai gerar a tabela 


function formatarDataBrasil(data){
    let dataFormatada = new Date(data + "T00:00:00");
    let dia = dataFormatada.getDate().toString().padStart(2,'0');
    let mes = (dataFormatada.getMonth()+1).toString().padStart(2,'0');
    let ano = dataFormatada.getFullYear();
    return dia+"/"+mes+"/"+ano;
}
function formatarDataAmericano(data){
  
    let dataFormatada = new Date(data + "T00:00:00");
    let dia = dataFormatada.getDate().toString().padStart(2,'0');
    let mes = (dataFormatada.getMonth()+1).toString().padStart(2,'0');
    let ano = dataFormatada.getFullYear();
    return ano+"-"+mes+"-"+dia;
}

// essas variaveis foram feitas para ver se o usuario esta editando ou cadastrando 
// pois eu tenho um  unico botão que grava mas ele tem duas funções cadastrar e atualizar
let editando = false;

// o id exameEmEdicao guarda o id do exame que eu devo editar
let idExameEmEdicao = null;

// aqui novamente eu decido se cadastro ou atualizo
let laudoExiste = false;


//conferindo o usuário logado 
const usuario = JSON.parse(sessionStorage.getItem("usuarioLogado"));
if (!usuario || usuario.perfil !== "FUNCIONARIO") {
    alert("Acesso não permitido.");
    window.location.href = "../index.html";
}

// input file = o campo que esta no html 
//change é o efeito de mudança se existir esse evento 
// o fileName esta no html como nome-arquivo
// o tamanho do imput for maior que 0 

inputFile.addEventListener('change', () => {
    if (inputFile.files.length > 0) {
    fileName.textContent = inputFile.files[0].name;
} else {
    fileName.textContent = "Nenhum arquivo selecionado";
}});

//fileName.textContent = inputFile.files.length > 0 ? inputFile.files[0].name : "Nenhum arquivo selecionado";

// evento de mostrar e ocultar 
// pincipal identifica a classe PRINCIPAL
exibir.addEventListener("click", () => {
    const mostrar = principal.style.display !== 'none';
    principal.style.display = mostrar ? 'none' : 'flex';
    exibir.textContent = mostrar ? 'Mostrar' : 'Ocultar';
});


function limparCamposCadastro() {
 editando = false;
  laudoExiste = false; //indica se o exame tem um laudo vinculado 
  idExameEmEdicao = null; // guarda qual exame esta sendo editado 
    form.reset(); // limpa todos os campos dentro de form 
     fileName.textContent = "Nenhum arquivo selecionado";
    //inputDataLaudo.disabled = true;
  //  gravar.textContent = "Gravar"; // o editar define se o botão gravar será um put ou um post
}

limparTela.addEventListener("click", e => {
    e.preventDefault(); // impede o formulario de ser enviado 
    limparCamposCadastro(); // limpa os campos do cadastro
    limparTabela(); // limpa a tabela criada dinamicamente
    inputNumeroPedido.value = "";
});

// criei uma variavel para limpar o botão do cadastro de exame 
limparCadastro.addEventListener("click", a=>{
    limparCamposCadastro(); // limpa os campos do cadastro
});

//BLOCO DE PESQUISA DO EXAME 
// gera a tabela 
// lista é um array de objetos que vieram la do back 
// o fetch converte automaticamente em um array js
pesquisar.addEventListener("click", async () => {
    const num = inputNumeroPedido.value;
    if (!num) return alert("Informe o número da requisição!");
    limparTabela();
    try {
        const lista = await exameCore.listarExamesPorPedido(num);
        preencherTabela(lista);
    } catch {
        alert("Erro ao buscar exames.");
    }
});

//td_data.innerText = formatarDataPadraoBrasil(exame.data);

// MONTAGEM DE TABELA DINAMICA 

function preencherTabela(lista) {
    tbody.innerHTML = ""; // limpa o conteudo 
    // primeiro bloco se a lista não tiver exame for = 0
    // uma mensagem é enviada para o local da tabela como Nenhum Exame Encontrado
    if (lista.length === 0) {
        tbody.innerHTML = `<tr><td colspan="10">Nenhum exame encontrado.</td></tr>`; 
        return; // para a função
    }
// forEach executa uma função uma vez para cada elemento do array 
// se o numero que eu pesquisei vir com mais elementos ele vai montar uma lista por vez 
// = ao (int i=0; i<exame.lenght; i++)
// createElement cria um novo elemento na memoria do html
lista.forEach(exame => {
        const tr = document.createElement("tr"); // eu declaro um tr pq tr é linha 
      
        // botao editar criado dinamicamente
        let botoes = `
            <button class="botao editar" onclick="editarExame(${exame.idExame})">Editar</button> 
        `;  
        // se o exame já tem laudo o botão baixar é criado dinamicamente
        if (exame.idLaudo) {
            botoes += `<button class="botao baixar" data-id="${exame.idExame}">Baixar</button>`;
        } else {
            botoes += `<button class="botao excluir" data-id="${exame.idExame}" data-status="${exame.status}">Excluir</button>`;
        }
        // montagem das colunas combinado com a montagem da linha
        // para cada exame será montado uma linha e as respectivas colunas 
        // ${ } SUBSTITUI POR STRING ALEM DE COLOCAR VARIAVEIS/ CALCULOS E CONDIÇÕES COMO O IF ELSE OU O TERNÁRIO 
        
        tr.innerHTML = `
    <td>${exame.idExame}</td>
    <td>${exame.paciente}</td>
    <td>${exame.medico}</td>
    <td>${exame.nomeExame}</td>
    <td>${exame.observacoes}</td>

    <td>${exame.dataExame ? formatarDataBrasil(exame.dataExame) : ""}</td>
    <td>${exame.status}</td>

    <td>${exame.idLaudo ?? ""}</td> 
    <td>${exame.dataLaudo ? formatarDataBrasil(exame.dataLaudo) : ""}</td>

    <td>${botoes}</td>
`;
        // insere os tr e td dentro do tbody criado no html 
        tbody.appendChild(tr);
    }); 

    adicionarEventosExcluir();
    adicionarEventosBaixar();
}

// limpo os dados da tabela apos a tabela ser criada e coloco sem nada "", ela é acionada com a função 
// que declarei la no topo 
function limparTabela() { tbody.innerHTML = ""; }

//excluir 
// pega os botoes criado dinamicamente
// o query selector seleciona os botoes criados dinamicamente
// é assync pq ele tem duas excuções distintas 
// uma do exame e outra do laudo, essa funlão exclui as duas 
function adicionarEventosExcluir() {

    document.querySelectorAll(".excluir").forEach(btn => {
        btn.onclick = async e => {
            // qual exame o botão excluir representa ? o target.dataset.id indica o id do exame a ser excluido e o status 
            // temos a regra de que se o status for pendente ele não pode ser excluido 
            const id = e.target.dataset.id;
            const status = e.target.dataset.status;

            if (status !== "PENDENTE") return alert("Só exames PENDENTES podem ser excluídos.");

            if (!confirm("Confirmar exclusão?")) return;

            try {
                await exameCore.excluirExame(id);
                alert("Exame excluído!");
                pesquisar.click();
            } catch {
                alert("Erro ao excluir.");
            }
        };
    });
}
//baixar o laudo 
// dataset conjunto de dados 
function adicionarEventosBaixar() {
    document.querySelectorAll(".baixar").forEach(btn => {
        btn.onclick = e => {
            const id = e.target.dataset.id;
            const url = `http://localhost:8080/laboratorio/rest/laudo/download/${id}/${usuario.perfil}/${usuario.idUsuario}`;
            window.open(url, "_blank"); // abre o dowload em outra aba do navegador 
        };
    });
}

//editar exame e laudo 
// o editar exame esta declarado la no botão da tabela e é executado aqui 
async function editarExame(idExame) {
    principal.style.display = "flex";
    exibir.textContent = "Ocultar";

    // guardo o id do exame que irei editar em idexame
    editando = true;
    idExameEmEdicao = idExame;

    // BLOCO NOVO DE TROCA E RESET INICIO 
    laudoExiste = false;
    inputStatusLaudo.value = "PENDENTE";
    inputIdLaudo.value = "";
    inputDataLaudo.value = "";
    inputFile.value = "";
    fileName.textContent = "Nenhum arquivo enviado";
    inputDataLaudo.disabled = false; 
    // BLOCO NOVO DE TROCA E RESET FIM 


    // Carregar exame
    // r = response 
    // await fetch espera 
    // conversão da resposta em json de verdade 
    const exame = await fetch(`http://localhost:8080/laboratorio/rest/exame/buscarPorId/${idExame}`).then(r => r.json());
    inputNumeroPedido.value = exame.numeroPedido;
    inputIdPaciente.value = exame.idPaciente;
    inputIdMedico.value = exame.idMedico;
    inputIdTipoExame.value = exame.idTipoExame;
    inputDataExame.value = exame.dataExame;
    inputObservacoes.value = exame.observacoes;

    // Carregar laudo enviando o idExame que esta relacionado ao laudo 
    const respLaudo = await fetch(`http://localhost:8080/laboratorio/rest/laudo/buscarPorExame/${idExame}`);

    if (respLaudo.ok) {
        const laudo = await respLaudo.json(); // aguardo a resposta json 
        laudoExiste = true; // se der verdadeiro 

// ativa os campos do laudo 
        inputStatusLaudo.value = "PRONTO";
        inputIdLaudo.value = laudo.idLaudo;
        inputDataLaudo.value = laudo.dataLaudo;
        inputDataLaudo.disabled = false;

        fileName.textContent = "Arquivo anexado";

// se não existir laudo fico em pendente 
    } else {
        laudoExiste = false;

        inputStatusLaudo.value = "PENDENTE";
        inputIdLaudo.value = "";
        inputDataLaudo.value = "";

        fileName.textContent = "Nenhum arquivo enviado";
    }

    gravar.textContent = "Gravar";
}

//cadastrar exame e laudo 
async function cadastrarExameELaudo() {

    // Validar número da requisição
    if (!inputNumeroPedido.value) {
        alert("Informe o número da requisição!");
        return;
    }
// novos bloco inicio verifica exame 
    //------ NOVO BLOCO VERIFICA EXAME 
     try {
        const examesExistentes = await exameCore.listarExamesPorPedido(Number(inputNumeroPedido.value));

        const jaExisteMesmoExame = examesExistentes.some(ex => ex.idTipoExame === Number(inputIdTipoExame.value)); 

        if (jaExisteMesmoExame) {
            alert("Exame já esta cadastrado para esta requisição");
            return;
        }
    } catch (erro) {
        console.error("Erro ao consultar exames existentes:", erro);
        alert("Erro ao verificar requisição.");
        return;
    }
// novos bloco fim  verifica exame 

    // Verificar se já existe requisição
    // eu achava que tinha que ter apenas um exame por requisição 
    // então eu fiz essa verificação
    // na realidade a ideia é listar todos os exames por requisição
  /*  try {
        const lista = await exameCore.listarExamesPorPedido(Number(inputNumeroPedido.value));
        if (lista.length > 0) {
            alert("Requisição já existente. Informe outra.");
            return;
        }
    } catch {}*/

    // Campos obrigatórios
    if (!inputIdPaciente.value || !inputIdMedico.value || !inputIdTipoExame.value || !inputDataExame.value ||!inputObservacoes.value) {
        alert("Preencha todos os campos obrigatórios.");
        return;
    }

    // monta o objeto para enviar ao back
    const exame = {
        idPaciente: Number(inputIdPaciente.value),
        idMedico: Number(inputIdMedico.value),
        idTipoExame: Number(inputIdTipoExame.value),
        numeroPedido: Number(inputNumeroPedido.value),
        dataExame: inputDataExame.value,
        observacoes: inputObservacoes.value,
        status: "PENDENTE"
    };

    try {
        const salvo = await exameCore.salvarExame(exame, "NOVO");

        if (!salvo || !salvo.idExame) {
            alert("Erro ao cadastrar exame.");
            return;
        }
// se der boa ele pega o idexame
        const idExame = salvo.idExame;
// verifica se foi anexado um pdf 
        if (inputFile.files.length > 0) {
            const formData = new FormData();
            formData.append("file", inputFile.files[0]);

// enviando laudo 
            formData.append("laudoVO", new Blob(
                [JSON.stringify({ idExame, dataLaudo: inputDataLaudo.value })],
                { type: "application/json" }
            ));
// metodo post do laudo o exame já foi enviado direto no exame-core
            await fetch("http://localhost:8080/laboratorio/rest/laudo/cadastrar", {
                method: "POST",
                body: formData
            });
        }

        alert("Cadastrado!");
        pesquisar.click();
        limparCamposCadastro();

    } catch (erro) {
        console.error(erro);
        alert("Erro ao cadastrar exame.");
    }
}

//Atualizar exame e laudo 
async function atualizarExameELaudo() {
//o idexame vem lá da edição 
// com isso eu capturo o restante do formulario/tabela
    const exame = {
        idExame: idExameEmEdicao,
        idPaciente: Number(inputIdPaciente.value),
        idMedico: Number(inputIdMedico.value),
        idTipoExame: Number(inputIdTipoExame.value),
        numeroPedido: Number(inputNumeroPedido.value),
        dataExame: inputDataExame.value,
        observacoes: inputObservacoes.value,
        status: inputStatusLaudo.value
    };

    // Atualizar exame primeiro 
    try {
        await fetch("http://localhost:8080/laboratorio/rest/exame/atualizar", {
            method: "PUT",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(exame)
        });
    } catch (erro) {
        console.error(erro);
        alert("Erro ao atualizar exame.");
        return;
    }

    // Atualizar ou cadastrar laudo
    // verifique se o usuario seleciona arquivo para cadastrar 
    // e ai atualiza a data 
    if (inputFile.files.length > 0) {

    //NOVA VERIFICAÇÃO DE DATA INICIO
        if(!inputDataLaudo.value){
            alert("Preencha a data do laudo antes de enviar o arquivo");
            return;
        }
    //FIM VERIFICAÇAO

// fd = formData eu abreviei o anterior eu mantive sem abreviar 
        const fd = new FormData();
        fd.append("file", inputFile.files[0]);

        fd.append("laudoVO", new Blob(
            [JSON.stringify({
                idExame: idExameEmEdicao,
                idLaudo: laudoExiste ? Number(inputIdLaudo.value) : null,
                dataLaudo: inputDataLaudo.value
            })],
            { type: "application/json" }
        ));

// eu poderia usar o metodo comentado logo abaixo 
// o ? = a if 
// : = se não 
// mas prefiri usar o if e else que eu ja uso 
 /*       const url = laudoExiste
            ? "http://localhost:8080/laboratorio/rest/laudo/atualizar"
            : "http://localhost:8080/laboratorio/rest/laudo/cadastrar";

        const method = laudoExiste ? "PUT" : "POST";
*/

// se o laudo existe eu só preciso atualizar 
// se o laudo não existe eu só
let url;
let method;

if (laudoExiste) {
    url = "http://localhost:8080/laboratorio/rest/laudo/atualizar";
    method = "PUT";
} else {
    url = "http://localhost:8080/laboratorio/rest/laudo/cadastrar";
    method = "POST";
}

//tento enviar o laudo 
        try {
            await fetch(url, { method, body: fd });
        } catch (erro) {
            console.error(erro);
            alert("Erro ao salvar laudo.");
            return;
        }
    }

    alert("Atualizado com sucesso!");
    pesquisar.click();
    limparCamposCadastro();
}
// se o evento de click for diferente de editar eu cadastro se não eu atualizo
// serve para identificar se o eveento de click for diferente de editando isso quer dizer que eu 
// devo cadastrar se não eu atualizo
gravar.addEventListener("click", () => {
    if (!editando) cadastrarExameELaudo(); 
    else atualizarExameELaudo();
});

