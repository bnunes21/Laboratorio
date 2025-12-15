const params = new URLSearchParams(window.location.search);
const numeroPedido = params.get("pedido");

const tbody = document.getElementById("tbody-exames");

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
const usuario = JSON.parse(sessionStorage.getItem("usuarioLogado"));

// segurança
if (!usuario || usuario.perfil !== "MEDICO") {
    alert("Acesso não permitido.");
    window.location.href = "../index.html";
}

carregarExames();

async function carregarExames() {
    tbody.innerHTML = `<tr><td colspan="6">Carregando...</td></tr>`;

    try {
        const lista = await exameCore.listarExamesPorPedido(numeroPedido);
        montarTabela(lista);

    } catch (e) {
        console.log("Erro ao carregar exames", e);
        tbody.innerHTML = `<tr><td colspan="6">Erro ao carregar.</td></tr>`;
    }
}

function montarTabela(lista) {
    tbody.innerHTML = "";

    if (lista.length === 0) {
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
            <td>${
                   ex.idLaudo
        ? `<button class="botao baixar" data-id="${ex.idExame}">Baixar</button>`
        : "Aguardando"
}</td>

        `;

        tbody.appendChild(tr);
    });
    // --- BAIXAR LAUDO ---
document.querySelectorAll(".baixar").forEach(btn => {
    btn.addEventListener("click", () => {

        const idExame = btn.dataset.id;

        const perfil = "MEDICO";
        const idUsuario = usuario.idUsuario;

        const url = `http://localhost:8080/laboratorio/rest/laudo/download/${idExame}/${perfil}/${idUsuario}`;

        window.open(url, "_blank");
    });
});

}
