//essa constante procura um tbody no documento html lincado no html 
const tbody = document.getElementById("tbody");
 

// o usuario logado vem da pagina que guarda temporariamente o usuarioLogado 
const usuarioLogado = JSON.parse(sessionStorage.getItem("usuarioLogado"));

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
// verifica o usuario logado, se for diferente de paciente o Acesso não é permitido
if (!usuarioLogado || usuarioLogado.perfil !== "PACIENTE") {
    alert("Acesso não permitido.");
    window.location.href = "../index.html"; // e redireciona para a tela inicial de login
}


// async = função onde ele é executada em partes, tipo um carro 
// poderiamos chamar o carro de assincrono, pois ele trabalha em partes
async function carregarRequisicoes() { 
      //pq é um post se eu vou carregar dados para a pagina?
    // bom pq logicamente eu tenho que enviar um dado para o back entender o que eu quero
    // por isso se usa o post, o post envia para receber 
    try {
        const response = await fetch("http://localhost:8080/laboratorio/rest/exame/listarPorPaciente", {
            method: "POST",  
            headers: { "Content-Type": "application/json" }, 
            body: JSON.stringify({ idUsuario: usuarioLogado.idUsuario }) // id do usuário logado
        });

        //transforma a resposta enviada como json em um objeto
        // a variavel lista contem o que foi solicitado ao servidor 
        const lista = await response.json(); // array de objetos json
        montarTabela(lista); // chamo a função LISTA e comeco a montar a tabela 

    } catch (erro) {
        console.log("Erro ao carregar requisições", erro);
        tbody.innerHTML = "<tr><td colspan='5'>Erro ao carregar</td></tr>"; // se der ruim aparece a mensagem de erro 
    }
}

// esse bloco abaixo é o da primeira tabela da tela inicial 
function montarTabela(lista) {
    tbody.innerHTML = ""; // remove as linhas que possam existir e garante que não exista duplicação

    // se não existir dados na lista aparece 0 e a mensagem Nenhuma requisição encontrada 
    if (lista.length === 0) {
        tbody.innerHTML = `<tr><td colspan="5">Nenhuma requisição encontrada.</td></tr>`;
        return;
    }

    lista.forEach(req => { //req = requisição do banco 
        //lista é um array de objetos 
        //forEach percorre p array
        const linhaTabela = document.createElement("tr");// cria a linha da tabela 
        // essa linha só aparece na tela com a appendChild
        //createElemente e appendChild tambem são funções nativas do java script api do dom 
        // o ${} insere os valores que vem do back
        linhaTabela.innerHTML = `
            <td>${req.id}</td>
            <td>${req.numeropedido}</td>
            <td class="alinhamento-esquerda">${req.nome}</td>
            <td>${req.date ? formatarDataBrasil(req.date): ""}</td>
            <td>
                <button onclick="verExames(${req.numeropedido})">Visualizar</button> 
            </td>`; 
            // esse verExames é um botão 
            // nesse bloco anterior, eu pego os dados e coloco nas linhas e colunas 
        tbody.appendChild(linhaTabela);
    });
}

function verExames(numeroPedido) {
    window.location.href = `examesPaciente.html?pedido=${numeroPedido}`;// vamos para outra pagina 
    // que no caso é os exames do paciente 
}

//carrega automaticamente a tabela 
carregarRequisicoes();
