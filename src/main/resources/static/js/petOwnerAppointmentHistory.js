/* ===========================
   HISTÓRICO DE AGENDAMENTOS
=========================== */

const token = localStorage.getItem("token");

const itensPorPagina = 3;

let paginaAtualHistorico = 1;
let historicoCompleto = [];


/* ===========================
   INICIALIZAÇÃO
=========================== */

document.addEventListener("DOMContentLoaded", async () => {

    if (!token) {
        window.location.href = "login.html";
        return;
    }


    document
        .getElementById("btnPaginaAnterior")
        ?.addEventListener("click", () => {

            if (paginaAtualHistorico > 1) {

                paginaAtualHistorico--;
                renderPaginaHistorico();

            }

        });


    document
        .getElementById("btnProximaPagina")
        ?.addEventListener("click", () => {

            const total =
                Math.ceil(
                    historicoCompleto.length / itensPorPagina
                );


            if (paginaAtualHistorico < total) {

                paginaAtualHistorico++;
                renderPaginaHistorico();

            }

        });


    await carregarHistorico();

});


/* ===========================
   CARREGAR HISTÓRICO
=========================== */


async function carregarHistorico() {

    const historicoLista =
        document.getElementById("historicoLista");

    const historicoMsg =
        document.getElementById("historicoMsg");


    try {

        historicoMsg.textContent = "Carregando...";


        const res = await fetch(
            `${BASE_URL}/appointments/my`,
            {
                headers: {
                    Authorization: `Bearer ${token}`
                }
            }
        );


        if (!res.ok) {
            throw new Error("Erro ao buscar histórico.");
        }


        const data = await res.json();


        historicoCompleto = data.content || []; // <-- pega o array de dentro do objeto paginado

        paginaAtualHistorico = 1;


        historicoMsg.textContent = "";


        if (historicoCompleto.length === 0) {

            historicoLista.innerHTML =
                "<p class='page-subtitle'>Sem histórico de serviços.</p>";

            document
                .getElementById("paginacao")
                ?.classList.add("hidden");

            return;

        }


        renderPaginaHistorico();


    }
    catch(error) {

        console.error(error);


        historicoMsg.textContent =
            "Erro ao carregar histórico.";

    }

}


/* ===========================
   PAGINAÇÃO
=========================== */


function atualizarPaginacaoHistorico() {


    const paginacao =
        document.getElementById("paginacao");


    const infoPagina =
        document.getElementById("infoPagina");


    const btnAnterior =
        document.getElementById("btnPaginaAnterior");


    const btnProxima =
        document.getElementById("btnProximaPagina");


    const totalPaginas =
        Math.max(
            1,
            Math.ceil(
                historicoCompleto.length /
                itensPorPagina
            )
        );


    if (!historicoCompleto.length) {

        paginacao.classList.add("hidden");
        return;

    }


    paginacao.classList.remove("hidden");


    infoPagina.textContent =
        `Página ${paginaAtualHistorico} de ${totalPaginas}`;


    btnAnterior.disabled =
        paginaAtualHistorico === 1;


    btnProxima.disabled =
        paginaAtualHistorico >= totalPaginas;

}



/* ===========================
   RENDERIZAÇÃO
=========================== */


function renderPaginaHistorico() {


    const historicoLista =
        document.getElementById("historicoLista");


    const inicio =
        (paginaAtualHistorico - 1) *
        itensPorPagina;


    const pagina =
        historicoCompleto.slice(
            inicio,
            inicio + itensPorPagina
        );


    historicoLista.innerHTML = "";


    pagina.forEach(ag => {


        const card =
            document.createElement("div");


        card.className =
            "content-card mb-15";


        const data =
            formatarData(
                ag.serviceDate
            );


        card.innerHTML = `

        <div class="flex-between">

            <div>

                <h4>${ag.serviceName}</h4>

                <p>
                    <strong>Pet:</strong>
                    ${ag.petName}
                </p>


                <p>
                    <strong>Pet sitter:</strong>
                    ${ag.petSitterName}
                </p>


                <p>
                    <strong>Data:</strong>
                    ${data}
                    às
                    ${formatarHora(ag.serviceTime)}
                </p>

            </div>


            <div class="status-actions">


                <span class="status-badge ${(ag.status || "").toLowerCase()}">

                    ${formatarStatus(ag.status)}

                </span>


                ${
                    ag.status === "PENDENTE"
                    ?
                    `
                    <button
                        class="btn-secondary btn-cancelar">
                        Cancelar
                    </button>
                    `
                    :
                    ""
                }


            </div>


        </div>

        `;



        const btnCancelar =
            card.querySelector(".btn-cancelar");


        if(btnCancelar){

            btnCancelar.addEventListener(
                "click",
                () => cancelarAgendamento(ag.id)
            );

        }


        historicoLista.appendChild(card);


    });


    atualizarPaginacaoHistorico();

}



/* ===========================
   CANCELAMENTO
=========================== */


async function cancelarAgendamento(id){


    if(!confirm(
        "Deseja cancelar este agendamento?"
    )) {
        return;
    }



    try {


        const res =
            await fetch(
                `${BASE_URL}/appointments/${id}/cancel`,
                {
                    method:"PUT",
                    headers:{
                        Authorization:
                        `Bearer ${token}`
                    }
                }
            );


        if(!res.ok){

            throw new Error(
                "Não foi possível cancelar."
            );

        }


        await carregarHistorico();


    }
    catch(error){

        console.error(error);

        alert(error.message);

    }

}



/* ===========================
   FORMATADORES
=========================== */


function formatarStatus(status){

    switch(status){

        case "PENDENTE":
            return "PENDENTE";

        case "ACEITO":
            return "ACEITO";

        case "EM_ANDAMENTO":
            return "EM ANDAMENTO";

        case "CONCLUIDO":
            return "FINALIZADO";

        case "RECUSADO":
            return "RECUSADO";

        default:
            return "-";

    }

}



function formatarData(data){

    if(!data)
        return "-";


    const partes =
        data.split("-");


    return partes.length === 3
        ?
        `${partes[2]}/${partes[1]}/${partes[0]}`
        :
        data;

}



function formatarHora(hora){

    return hora
        ?
        hora.slice(0,5)
        :
        "-";

}