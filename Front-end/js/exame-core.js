

// recebe como parametro o numero do pedido e envia para o back e faz a busca 
// aqui o numeroPedido vem do funcionario que esta ligado ao laudo-exame
//tambem do examepaciente/examemedico

async function listarExamesPorPedido(numeroPedido) {
    const url = `http://localhost:8080/laboratorio/rest/exame/listarPorPedido/${numeroPedido}`;// bate la no back 
    const resposta = await fetch(url,{method: "GET"}); //SE EU ENVIAR APENAS URL E NÃO ACRESCENTAR O GET 
    // FUNCIONA IGUAL PQ O SERVIDOR ENTENDE QUE É UM GET
    if (!resposta.ok) throw new Error("Erro ao buscar exames");
    return await resposta.json();
}

// BUSCAR POR ID
async function buscarExamePorId(id) {
    const url = `http://localhost:8080/laboratorio/rest/exame/buscarPorId/${id}`;
    const resposta = await fetch(url);

    if (!resposta.ok) throw new Error("Erro ao buscar exame");

    return await resposta.json();
}

// EXCLUIR EXAME
async function excluirExame(id) {
    const url = `http://localhost:8080/laboratorio/rest/exame/excluir/${id}`;
    const resposta = await fetch(url, { method: "DELETE" });

    if (!resposta.ok) throw new Error("Erro ao excluir exame");

    return await resposta.text(); // true / false
}

// Só cadastrar exame 
async function salvarExame(exame, modo) {
    const url = modo === "NOVO"
        ? "http://localhost:8080/laboratorio/rest/exame/cadastrar"
        : "";
// eu iria colocar o editar aqui, mas preferi manter na raiz, já que só o funcionario utiliza ele 
// se for novo é post ? se não é put 
// mas o put não existe pq eu fiz direto 
    const metodo = modo === "NOVO" ? "POST" : "PUT";

    const resposta = await fetch(url, {
        method: metodo,
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(exame)
    });

    if (!resposta.ok) throw new Error("Erro ao salvar");
    return await resposta.json();

    // return await resposta.text();
}

// BAIXAR LAUDO
function baixarLaudo(idLaudo) {
    window.open(
        `http://localhost:8080/laboratorio/rest/laudo/download/${idLaudo}`,
        "_blank"
    );
}

// EXPORTAR PARA OUTROS ARQUIVOS
window.exameCore = {
    listarExamesPorPedido,
    buscarExamePorId,
    excluirExame,
    salvarExame,
    baixarLaudo
};
