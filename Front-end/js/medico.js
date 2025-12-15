
const tbodyReq = document.getElementById("tbody-requisicoes");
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
if (!usuarioLogado || usuarioLogado.perfil !== "MEDICO") {
    alert("Acesso não permitido.");
    window.location.href = "../index.html";
}
async function carregarRequisicoes() {
        try {
        const resp = await fetch("http://localhost:8080/laboratorio/rest/exame/listarPorMedico", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ idUsuario: usuarioLogado.idUsuario })
        });

        const lista = await resp.json();
        montarTabelaRequisicoes(lista);

    } catch (erro) {
        console.log("Erro ao carregar requisições", erro);
        tbodyReq.innerHTML = `<tr><td colspan="5">Erro ao carregar.</td></tr>`;
    }
}

function montarTabelaRequisicoes(lista) {
    tbodyReq.innerHTML = "";

    if (lista.length === 0) {
        tbodyReq.innerHTML = `<tr><td colspan="5">Nenhuma requisição encontrada.</td></tr>`;
        return;
    }

    lista.forEach(req => {
        const linhas = document.createElement("tr");

       linhas.innerHTML = `
    <td>${req.id}</td>
    <td>${req.numeropedido}</td>
    <td class="alinhamento-esquerda">${req.nome}</td>
    <td>${req.date ? formatarDataBrasil(req.date):""}</td>
    <td>
        <button onclick="window.location.href='./examesMedico.html?pedido=${req.numeropedido}'">
            Ver Exames
        </button>
    </td>
`;
        tbodyReq.appendChild(linhas);
    });
}
carregarRequisicoes();
