const parametros = new URLSearchParams(window.location.search);// essa linha faz referencia a pagina anterior 
//endereço atual da pagina/ .search pega os parametros
// transforma em string assim permitindo eu manipular
// params vira um objeto 
const numeroPedido = parametros.get("pedido");//ao clicar clicamos em uma linha na pagina anterior 
//pegamos o numero e somos direcionados a essa pagina pelo numero/ paametro que veio na url


const tbody = document.getElementById("tbody-exames"); // pegamos o elemento do id la no html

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
const usuario = JSON.parse(sessionStorage.getItem("usuarioLogado")); // usuario logado 
// dados da pagina temporarios 

// verificação 
if (!usuario || usuario.perfil !== "PACIENTE") {
    alert("Acesso não permitido.");
    window.location.href = "../index.html";
}

carregarExames();

async function carregarExames() { // carrego os exames existentes para aquele id
    try {
        const lista = await exameCore.listarExamesPorPedido(numeroPedido);
        //eu fiz o metodo de envio na outra pagina pq tanto paciente quando medico utilizam o mesmo metodo
        // assim eu não poluo o código 
        montarTabela(lista); // monta a tabela 
    } catch (e) {
        console.log("Erro ao carregar exames", e);
        tbody.innerHTML = `<tr><td colspan="6">Erro ao carregar.</td></tr>`; // avisos de erro 
    }
}
// esse bloco abaixo é o da segunda tabela que abre quando eu clico em visualizar na grade 

//OPERADOR TERNÁRIO SLIDE PROFESSOR 6 DE JAVA SCRIPT 
// 
function montarTabela(lista) {
    tbody.innerHTML = ""; //limpar a tabela atual 

    if (lista.length === 0) { // se não vier nenhum dado sera 0 e se for 0 é pq não tem exame então a mensagem
        tbody.innerHTML = `<tr><td colspan="6">Nenhum exame encontrado.</td></tr>`;
        return;
    }

    lista.forEach(ex => {
        const tr = document.createElement("tr");

        tr.innerHTML = `
            <td>${ex.idExame}</td>
            <td>${ex.nomeExame}</td>
            <td>${ex.observacoes}</td>
            <td>${ex.dataExame ? formatarDataBrasil(ex.dataExame): ""}</td>
            <td>${ex.status}</td>
           <td>${ex.idLaudo
        ? `<button class="botao baixar" data-id="${ex.idExame}">Baixar</button>` // abre o botão baixar 
        // se não tiver laudo aparece aguardando se tiver ele abre o botão
        : "Aguardando" // ou aguardando caso não tenha laudo cadastrado 
}</td>

        `;

        tbody.appendChild(tr);
    });

document.querySelectorAll(".baixar").forEach(bt => { //.baixar é o botão criado dinamicamente pelo java script 
 
    bt.addEventListener("click", () => { // e esse bloco executa através do evento de click
        const idExame = bt.dataset.id; // transforma o botao no id assim ele sabe qual exame baixar 

        const perfil = "PACIENTE";
        const idUsuario = usuario.idUsuario;

        const url = `http://localhost:8080/laboratorio/rest/laudo/download/${idExame}/${perfil}/${idUsuario}`;
        // qual exame baixar, qual o perfil e qual o usuário

        window.open(url, "_blank"); //window representa o atual navegador aberto
        // url endereco  o _blanck abre uma nova aba para baixar 
        // ou seja todo window.open(url, "_blank"); carrega o idexame o perfil e o usuario 
        // quem baixa o doc é o navegador 
        // poderia deixar sem o blanck mas é melhor com ele 
    });
});

}
