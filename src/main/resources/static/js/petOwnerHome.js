/* ===========================
   MODAL
=========================== */

function showModal(title, message, type = "info") {

    const modal = document.getElementById("modalMessage");
    const modalTitle = document.getElementById("modalTitle");
    const modalText = document.getElementById("modalText");
    const modalContent = modal?.querySelector(".modal-content");

    if (!modal || !modalTitle || !modalText || !modalContent) {
        console.error("Modal não encontrado.");
        return;
    }

    modalTitle.textContent = title;
    modalText.textContent = message;

    modalContent.classList.remove(
        "popup-success",
        "popup-error",
        "popup-warning",
        "popup-info"
    );

    modalContent.classList.add(`popup-${type}`);

    modal.classList.remove("hidden");
}

function closeModal() {

    document
        .getElementById("modalMessage")
        ?.classList.add("hidden");

}

/* ===========================
   ESTADO GLOBAL
=========================== */

const token = localStorage.getItem("token");
const itensPorPagina = 3;
let paginaAtualHistorico = 1;
let historicoCompleto = [];

const itensPorPaginaPets = 6;
let paginaAtualPets = 1;
let petsCompleto = [];

const itensPorPaginaSitters = 6;
let paginaAtualSitters = 1;
let sittersCompleto = [];

let perfilAtualId = null;
let criarPerfilBtn = null;

/* ===========================
   HISTÓRICO / PAGINAÇÃO
=========================== */

function atualizarPaginacaoHistorico() {
    const paginacao = document.getElementById("paginacao");
    const infoPagina = document.getElementById("infoPagina");
    const btnAnterior = document.getElementById("btnPaginaAnterior");
    const btnProxima = document.getElementById("btnProximaPagina");

    const totalPaginas = Math.max(
        1,
        Math.ceil(historicoCompleto.length / itensPorPagina)
    );

    if (historicoCompleto.length === 0) {
        paginacao.classList.add("hidden");
        return;
    }

    paginacao.classList.remove("hidden");

    infoPagina.textContent =
        `Página ${paginaAtualHistorico} de ${totalPaginas}`;

    btnAnterior.disabled = paginaAtualHistorico === 1;
    btnProxima.disabled = paginaAtualHistorico >= totalPaginas;
}

function renderPaginaHistorico() {

    const historicoLista = document.getElementById("historicoLista");

    const inicio = (paginaAtualHistorico - 1) * itensPorPagina;
    const fim = inicio + itensPorPagina;

    const pagina = historicoCompleto.slice(inicio, fim);

    historicoLista.innerHTML = "";

    pagina.forEach(ag => {

        const card = document.createElement("div");
        card.className = "content-card mb-15";

        let data = ag.serviceDate;

        if (data) {
            const p = data.split("-");
            data = `${p[2]}/${p[1]}/${p[0]}`;
        }

        card.innerHTML = `
            <div class="flex-between">
                <div>
                    <h4>${ag.serviceName}</h4>
                    <p><strong>Pet:</strong> ${ag.petName}</p>
                    <p><strong>pet sitter:</strong> ${ag.petSitterName}</p>
                    <p><strong>Data:</strong> ${data} às ${ag.serviceTime.slice(0, 5)}</p>
                </div>

                <div class="status-actions">

                    <span class="status-badge ${(ag.status || "").toLowerCase()}">
                        ${formatarStatus(ag.status)}
                    </span>

                    ${ag.status === "PENDENTE"
                        ? `<button
                            class="btn-secondary btn-cancelar"
                            data-id="${ag.id}">
                            Cancelar
                        </button>`
                        : ""
                    }

                </div>
            </div>
        `;

        const btnCancelar = card.querySelector(".btn-cancelar");

        if (btnCancelar) {
            btnCancelar.addEventListener(
                "click",
                () => cancelarAgendamento(ag.id)
            );
        }

        if (ag.history) {

            const hist = document.createElement("div");
            hist.className = "history-box";

            hist.innerHTML = "<div class='history-title'>Histórico</div>";

            ag.history
                .split("\n")
                .filter(l => l.trim())
                .forEach(l => {

                    const item = document.createElement("div");
                    item.className = "history-item";
                    item.textContent = l;

                    hist.appendChild(item);

                });

            card.appendChild(hist);
        }

        historicoLista.appendChild(card);

    });

    atualizarPaginacaoHistorico();

}

function formatarStatus(status) {
    switch (status) {
        case "PENDENTE":
            return "PENDENTE";
        case "ACEITO":
            return "ACEITO";
        case "RECUSADO":
            return "RECUSADO";
        case "EM_ANDAMENTO":
            return "EM ANDAMENTO";
        case "CONCLUIDO":
            return "FINALIZADO";
        default:
            return status || "-";
    }
}

function formatarData(data) {
    if (!data) return "-";
    const partes = data.split("-");
    return partes.length === 3 ? `${partes[2]}/${partes[1]}/${partes[0]}` : data;
}

function formatarHora(hora) {
    return hora ? hora.slice(0, 5) : "-";
}

/* ===========================
   INICIALIZAÇÃO
=========================== */

document.addEventListener('DOMContentLoaded', async function () {

    if (!token) {
        window.location.href = "login.html";
        return;
    }

    // Modal (botões de fechar)
    document.getElementById("closeModal")
        ?.addEventListener("click", closeModal);

    document.getElementById("btnCloseModal")
        ?.addEventListener("click", closeModal);

    document.getElementById("modalMessage")
        ?.addEventListener("click", (e) => {
            if (e.target.id === "modalMessage") {
                closeModal();
            }
        });

    document.getElementById('cadastrarPetBtn')
        ?.addEventListener('click', () => window.location.href = 'petCreate.html');

    criarPerfilBtn = document.getElementById("criarPerfilBtn");

    document.getElementById("btnToggleBusca")?.addEventListener("click", () => {
        document.getElementById("secaoBuscaSitter").classList.toggle("hidden");
    });

    document.getElementById('btnBuscarSitter')?.addEventListener('click', () => {
        const termo = document.getElementById('buscaSitter')?.value.trim();
        if (termo) {
            window.location.href = `petSitterSearch.html?search=${encodeURIComponent(termo)}`;
        } else {
            window.location.href = 'petSitterSearch.html';
        }
    });

    document.getElementById('btnLimparBusca')?.addEventListener('click', () => {
        document.getElementById('buscaSitter').value = '';
    });


  document.getElementById("btnAbrirHistorico")
    ?.addEventListener("click", () => {
        window.location.href = "petOwnerAppointmentHistory.html";
    });

    document.getElementById("btnPaginaAnterior")?.addEventListener("click", () => {
        if (paginaAtualHistorico > 1) {
            paginaAtualHistorico--;
            renderPaginaHistorico();
        }
    });

    document.getElementById("btnProximaPagina")?.addEventListener("click", () => {
        const total = Math.ceil(historicoCompleto.length / itensPorPagina);
        if (paginaAtualHistorico < total) {
            paginaAtualHistorico++;
            renderPaginaHistorico();
        }
    });

    document.getElementById("btnPetAnterior")?.addEventListener("click", () => {
        if (paginaAtualPets > 1) {
            paginaAtualPets--;
            renderPaginaPets();
        }
    });

    document.getElementById("btnPetProxima")?.addEventListener("click", () => {
        const total = Math.ceil(petsCompleto.length / itensPorPaginaPets);
        if (paginaAtualPets < total) {
            paginaAtualPets++;
            renderPaginaPets();
        }
    });

    document.getElementById("btnSitterAnterior")?.addEventListener("click", () => {
        if (paginaAtualSitters > 1) {
            paginaAtualSitters--;
            renderPaginaSitters();
        }
    });

    document.getElementById("btnSitterProxima")?.addEventListener("click", () => {
        const total = Math.ceil(sittersCompleto.length / itensPorPaginaSitters);
        if (paginaAtualSitters < total) {
            paginaAtualSitters++;
            renderPaginaSitters();
        }
    });

    await verificarPerfil();
    carregarPets();
    carregarSitters();

});

/* ===========================
   PERFIL
=========================== */

async function verificarPerfil() {

    try {

        const res = await fetch(`${BASE_URL}/petowners/me`, {
            headers: {
                Authorization: `Bearer ${token}`
            }
        });

        if (res.status === 401 || res.status === 403) {
            localStorage.removeItem("token");
            window.location.href = "login.html";
            return;
        }

        // Usuário ainda não possui perfil
        if (res.status === 404) {

            if (criarPerfilBtn) {
                criarPerfilBtn.textContent = "Criar Perfil";
                criarPerfilBtn.onclick = () => {
                    window.location.href = "petOwnerProfileCreate.html";
                };
            }

            return;
        }

        if (!res.ok) {
            throw new Error("Erro ao buscar perfil.");
        }

        const perfil = await res.json();

        perfilAtualId = perfil.id;

        const userNameDisplay = document.getElementById("userNameDisplay");

        if (userNameDisplay && perfil.name) {
            userNameDisplay.textContent = perfil.name.split(" ")[0];
        }

        if (criarPerfilBtn) {
            criarPerfilBtn.textContent = "Meu perfil";
            criarPerfilBtn.onclick = () => {
                window.location.href = `petOwnerProfile.html?id=${perfil.id}`;
            };
        }

    } catch (e) {

        console.error("Erro ao verificar perfil:", e);

        if (criarPerfilBtn) {
            criarPerfilBtn.textContent = "Criar perfil";
            criarPerfilBtn.onclick = () => {
                window.location.href = "petOwnerProfileCreate.html";
            };
        }
    }
}

/* ===========================
   PETS
=========================== */

function criarCardPet(pet) {
    const card = document.createElement("div");
    card.className = "content-card";
    card.innerHTML = `
        <div>
            <h4> ${pet.name}</h4>
            <p class="mt-5">${pet.specie} (${pet.breed})</p>
        </div>
        <button class="btn-secondary" onclick="window.location.href='petProfile.html?id=${pet.id}'">Ver perfil</button>
    `;
    return card;
}

function atualizarPaginacaoPets() {
    const paginacao = document.getElementById("paginacaoPets");
    const infoPagina = document.getElementById("infoPaginaPets");
    const btnAnterior = document.getElementById("btnPetAnterior");
    const btnProxima = document.getElementById("btnPetProxima");

    if (!paginacao || !infoPagina || !btnAnterior || !btnProxima) return;

    const totalPaginas = Math.max(
        1,
        Math.ceil(petsCompleto.length / itensPorPaginaPets)
    );

    if (petsCompleto.length === 0) {
        paginacao.classList.add("hidden");
        return;
    }

    paginacao.classList.remove("hidden");
    infoPagina.textContent = `Página ${paginaAtualPets} de ${totalPaginas}`;
    btnAnterior.disabled = paginaAtualPets === 1;
    btnProxima.disabled = paginaAtualPets >= totalPaginas;
}

function renderPaginaPets() {
    const petsLista = document.getElementById('petsLista');
    if (!petsLista) return;

    const inicio = (paginaAtualPets - 1) * itensPorPaginaPets;
    const fim = inicio + itensPorPaginaPets;
    const pagina = petsCompleto.slice(inicio, fim);

    petsLista.innerHTML = "";

    if (petsCompleto.length === 0) {
        petsLista.innerHTML = "<p class='page-subtitle'>Ainda não tem pets registados.</p>";
        atualizarPaginacaoPets();
        return;
    }

    pagina.forEach(pet => {
        petsLista.appendChild(criarCardPet(pet));
    });

    atualizarPaginacaoPets();
}

async function carregarPets() {
    const petsLista = document.getElementById('petsLista');
    const totalPetsEl = document.getElementById('totalPets');

    try {
        const res = await fetch(`${BASE_URL}/pets/my`, { headers: { Authorization: `Bearer ${token}` } });
        if (!res.ok) throw new Error("Erro");

        const pets = await res.json();
        if (totalPetsEl) totalPetsEl.textContent = pets.length;

        petsCompleto = pets;
        paginaAtualPets = 1;

        renderPaginaPets();
    } catch (e) {
        petsLista.innerHTML = "<p class='page-subtitle'>Erro ao carregar os pets.</p>";
    }
}

/* ===========================
   PET SITTERS
=========================== */

function criarCardSitter(sitter) {
    let precoTexto = "Sob consulta";
    if (sitter.servicePrices) {
        try {
            const precosObj = JSON.parse(sitter.servicePrices);
            const valores = Object.values(precosObj);
            if (valores.length > 0) precoTexto = `R$ ${parseFloat(valores[0]).toFixed(2)} / hora`;
        } catch (e) { }
    }

    const card = document.createElement("div");
    card.className = "content-card";
    card.innerHTML = `
        <div>
            <h4 class="flex-between">
                ${sitter.name}
                <span class="status-badge novo">⭐ Novo</span>
            </h4>
            <p class="mt-8">${sitter.specialty || 'Disponível para cuidados'}</p>
            <p class="price-tag">${precoTexto}</p>
        </div>
        <button onclick="window.location.href='petSitterProfile.html?id=${sitter.id}'">Agendar serviço</button>
    `;
    return card;
}

function atualizarPaginacaoSitters() {
    const paginacao = document.getElementById("paginacaoSitters");
    const infoPagina = document.getElementById("infoPaginaSitters");
    const btnAnterior = document.getElementById("btnSitterAnterior");
    const btnProxima = document.getElementById("btnSitterProxima");

    if (!paginacao || !infoPagina || !btnAnterior || !btnProxima) return;

    const totalPaginas = Math.max(
        1,
        Math.ceil(sittersCompleto.length / itensPorPaginaSitters)
    );

    if (sittersCompleto.length === 0) {
        paginacao.classList.add("hidden");
        return;
    }

    paginacao.classList.remove("hidden");
    infoPagina.textContent = `Página ${paginaAtualSitters} de ${totalPaginas}`;
    btnAnterior.disabled = paginaAtualSitters === 1;
    btnProxima.disabled = paginaAtualSitters >= totalPaginas;
}

function renderPaginaSitters() {
    const sittersLista = document.getElementById('sittersLista');
    if (!sittersLista) return;

    const inicio = (paginaAtualSitters - 1) * itensPorPaginaSitters;
    const fim = inicio + itensPorPaginaSitters;
    const pagina = sittersCompleto.slice(inicio, fim);

    sittersLista.innerHTML = "";

    if (sittersCompleto.length === 0) {
        sittersLista.innerHTML = "<p class='page-subtitle'>Nenhum pet sitter.</p>";
        atualizarPaginacaoSitters();
        return;
    }

    pagina.forEach(sitter => {
        sittersLista.appendChild(criarCardSitter(sitter));
    });

    atualizarPaginacaoSitters();
}

async function carregarSitters() {
    const sittersLista = document.getElementById('sittersLista');
    try {
        const res = await fetch(`${BASE_URL}/petsitters`, { headers: { Authorization: `Bearer ${token}` } });
        if (!res.ok) throw new Error("Erro");

        const data = await res.json();

        sittersCompleto = data.content || []; // <-- pega o array de dentro do objeto paginado
        paginaAtualSitters = 1;

        renderPaginaSitters();
    } catch (e) {
        sittersLista.innerHTML = "<p class='page-subtitle'>Erro ao carregar os pet sitteres.</p>";
    }
}