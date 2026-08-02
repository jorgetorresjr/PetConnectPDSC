const token = localStorage.getItem("token");

let paginaAtual = 0;
const tamanhoPagina = 10;

document.addEventListener('DOMContentLoaded', () => {
    const params = new URLSearchParams(window.location.search);
    const termoBusca = params.get('search');
    const cidadeBusca = params.get('city');
    const precoMinBusca = params.get('minPrice');
    const precoMaxBusca = params.get('maxPrice');

    if (termoBusca) document.getElementById('buscaInput').value = termoBusca;
    if (cidadeBusca) document.getElementById('cidadeInput').value = cidadeBusca;
    if (precoMinBusca) document.getElementById('precoMinInput').value = precoMinBusca;
    if (precoMaxBusca) document.getElementById('precoMaxInput').value = precoMaxBusca;

    if (termoBusca || cidadeBusca || precoMinBusca || precoMaxBusca) {
        buscar(0);
    }

    document.getElementById('btnBuscar').addEventListener('click', () => buscar(0));

    document.getElementById('btnLimpar').addEventListener('click', () => {
        document.getElementById('buscaInput').value = '';
        document.getElementById('cidadeInput').value = '';
        document.getElementById('precoMinInput').value = '';
        document.getElementById('precoMaxInput').value = '';
        buscar(0);
    });

    ['buscaInput', 'cidadeInput', 'precoMinInput', 'precoMaxInput'].forEach(id => {
        document.getElementById(id).addEventListener('keydown', (e) => {
            if (e.key === 'Enter') buscar(0);
        });
    });
});

async function buscar(page = 0) {
    const termo = document.getElementById('buscaInput')?.value.trim();
    const cidade = document.getElementById('cidadeInput')?.value.trim();
    const precoMin = document.getElementById('precoMinInput')?.value.trim();
    const precoMax = document.getElementById('precoMaxInput')?.value.trim();

    const div = document.getElementById('resultados');
    div.innerHTML = '<p>Buscando...</p>';

    paginaAtual = page;

    let url = `${BASE_URL}/petsitters?page=${page}&size=${tamanhoPagina}`;
    if (termo) url += `&search=${encodeURIComponent(termo)}`;
    if (cidade) url += `&city=${encodeURIComponent(cidade)}`;
    if (precoMin) url += `&minPrice=${encodeURIComponent(precoMin)}`;
    if (precoMax) url += `&maxPrice=${encodeURIComponent(precoMax)}`;

    try {
        const res = await fetch(url, {
            headers: { "Authorization": "Bearer " + token }
        });

        const data = await res.json();
        div.innerHTML = "";

        const sitters = data.content || [];

        if (sitters.length === 0) {
            div.innerHTML = "<p class='page-subtitle'>Nenhum pet sitter encontrado.</p>";
            renderPaginacao(data);
            return;
        }

        sitters.forEach(ps => {
            let precoTexto = "Sob consulta";
            if (ps.servicePrices) {
                try {
                    const precosObj = JSON.parse(ps.servicePrices);
                    const valores = Object.values(precosObj);
                    if (valores.length > 0) precoTexto = `R$ ${parseFloat(valores[0]).toFixed(2)} / hora`;
                } catch (e) {}
            }

            const card = document.createElement("div");
            card.className = "content-card";
            card.innerHTML = `
                <div>
                    <h4>${ps.name}</h4>
                    <p class="mt-8">${ps.specialty || 'Disponível para cuidados'}</p>
                    <p class="price-tag">${precoTexto}</p>
                    <p><strong>Cidade:</strong> ${ps.address?.city || "-"}</p>
                    <p><strong>Bairro:</strong> ${ps.address?.neighborhood || "-"}</p>
                </div>
                <button onclick="window.location.href='petSitterProfile.html?id=${ps.id}'">Agendar serviço</button>
            `;
            div.appendChild(card);
        });

        renderPaginacao(data);
    } catch (e) {
        console.error(e);
        div.innerHTML = '<p class="page-subtitle">Erro ao buscar pet sitteres.</p>';
    }
}

function renderPaginacao(data) {
    if (!data || typeof data.totalPages !== 'number') return;

    const div = document.getElementById('resultados');
    const paginaAtualNum = data.page; // 0-indexed
    const totalPages = data.totalPages;

    if (totalPages <= 1) return; // não mostra navegação se só tem 1 página

    const container = document.createElement('div');
    container.className = 'pagination-controls';

    // Botão "anterior"
    const btnAnterior = document.createElement('button');
    btnAnterior.textContent = '‹';
    btnAnterior.className = 'page-nav';
    btnAnterior.disabled = data.first;
    btnAnterior.onclick = () => buscar(paginaAtualNum - 1);
    container.appendChild(btnAnterior);

    // Números de página
    const paginas = getPageNumbers(paginaAtualNum, totalPages);
    paginas.forEach(p => {
        if (p === '...') {
            const span = document.createElement('span');
            span.textContent = '...';
            span.className = 'page-ellipsis';
            container.appendChild(span);
        } else {
            const btn = document.createElement('button');
            btn.textContent = p + 1; // exibe 1-indexed pro usuário
            btn.className = 'page-number' + (p === paginaAtualNum ? ' active' : '');
            btn.onclick = () => buscar(p);
            container.appendChild(btn);
        }
    });

    // Botão "próxima"
    const btnProxima = document.createElement('button');
    btnProxima.textContent = '›';
    btnProxima.className = 'page-nav';
    btnProxima.disabled = data.last;
    btnProxima.onclick = () => buscar(paginaAtualNum + 1);
    container.appendChild(btnProxima);

    div.appendChild(container);

    // Info de resultados totais, embaixo da navegação
    const info = document.createElement('p');
    info.className = 'pagination-info';
    info.textContent = `${data.totalElements} resultado${data.totalElements !== 1 ? 's' : ''} — página ${paginaAtualNum + 1} de ${totalPages}`;
    div.appendChild(info);
}

/**
 * Gera a lista de números de página a exibir, com reticências
 * quando há muitas páginas. Ex: [0,1,2,3,'...',9] para pág. 1 de 10.
 * Sempre mostra a primeira, a última, e uma janela ao redor da atual.
 */
function getPageNumbers(atual, total) {
    const janela = 1; // quantas páginas mostrar de cada lado da atual
    const paginas = [];

    for (let i = 0; i < total; i++) {
        const isPrimeira = i === 0;
        const isUltima = i === total - 1;
        const isPertoDaAtual = Math.abs(i - atual) <= janela;

        if (isPrimeira || isUltima || isPertoDaAtual) {
            paginas.push(i);
        } else if (paginas[paginas.length - 1] !== '...') {
            paginas.push('...');
        }
    }

    return paginas;
}