const BASE_URL = "http://localhost:8080";

/* ===========================
   MODAL GLOBAL
=========================== */

function showModal(title, message, type = "info") {
    const modal = document.getElementById("modalMessage");
    const modalTitle = document.getElementById("modalTitle");
    const modalText = document.getElementById("modalText");
    const modalContent = modal?.querySelector(".modal-content");

    if (!modal || !modalTitle || !modalText) {
        console.error("Modal não encontrado.");
        return;
    }

    modalTitle.textContent = title;
    modalText.textContent = message;

    if (modalContent) {
        modalContent.classList.remove(
            "popup-success",
            "popup-error",
            "popup-warning",
            "popup-info"
        );

        modalContent.classList.add(`popup-${type}`);
    }

    modal.classList.remove("hidden");
}

function closeModal() {
    document.getElementById("modalMessage")?.classList.add("hidden");
}

/* ===========================
   INICIALIZAÇÃO
=========================== */

window.addEventListener("DOMContentLoaded", () => {

    document.getElementById("closeModal")
        ?.addEventListener("click", closeModal);

    document.getElementById("btnCloseModal")
        ?.addEventListener("click", closeModal);

    document.getElementById("modalMessage")
        ?.addEventListener("click", e => {
            if (e.target.id === "modalMessage") {
                closeModal();
            }
        });

    setupLogoutButton();

    // Se já estiver autenticado, vai direto para a Home correta
    

});

/* ===========================
   REDIRECIONAMENTO
=========================== */

async function redirecionarPorPerfil(token) {

    try {

        const payload = JSON.parse(atob(token.split(".")[1]));
        const role = payload.role;

        console.log("[Login] Perfil:", role);

        switch (role) {

            case "PO":
                window.location.href = "petOwnerHome.html";
                break;

            case "PS":
                window.location.href = "petSitterHome.html";
                break;

            case "AD":
                window.location.href = "adminServices.html";
                break;

            default:
                localStorage.removeItem("token");
                break;
        }

    } catch (err) {

        console.error("Erro ao ler token:", err);
        localStorage.removeItem("token");

    }

}

/* ===========================
   LOGIN
=========================== */

async function realizarLogin(email, senha, erroEl) {

    if (erroEl) {

        erroEl.classList.add("hidden");
        erroEl.textContent = "";

    }

    if (!email || !senha) {

        if (erroEl) {

            erroEl.textContent = "Preencha e-mail e senha.";
            erroEl.classList.remove("hidden");

        }

        return;

    }

    try {

        const response = await fetch(`${BASE_URL}/auth/login`, {

            method: "POST",

            headers: {
                "Content-Type": "application/json"
            },

            body: JSON.stringify({
                email,
                senha
            })

        });

       if (response.ok) {
    const data = await response.json();
    localStorage.setItem("token", data.token);
    await redirecionarPorPerfil(data.token);
    return;
}

let mensagem = "Erro ao realizar login.";

const raw = await response.text();

try {
    const data = JSON.parse(raw);
    mensagem = data.message || data.errors?.[0]?.defaultMessage || mensagem;
} catch {
    // não é JSON, então é texto puro mesmo (como retorna seu backend hoje)
    mensagem = raw || mensagem;
}

if (erroEl) {
    erroEl.textContent = mensagem;
    erroEl.classList.remove("hidden");
}

    } catch (err) {

        console.error(err);

        if (erroEl) {

            erroEl.textContent = "Erro de conexão com o servidor.";
            erroEl.classList.remove("hidden");

        }

    }

}

/* ===========================
   FORM LOGIN
=========================== */

const formLogin = document.getElementById("form-login");

if (formLogin) {

    formLogin.addEventListener("submit", async (e) => {

        e.preventDefault();

        const email = document.getElementById("email").value.trim();
        const senha = document.getElementById("senha").value;

        const erroEl = document.getElementById("mensagemErro");

        await realizarLogin(email, senha, erroEl);

    });

}

/* ===========================
   LOGOUT
=========================== */

function setupLogoutButton() {

    const btnLogout = document.getElementById("btnLogout");

    if (!btnLogout) return;

    btnLogout.addEventListener("click", async () => {

        const token = localStorage.getItem("token");

        try {

            await fetch(`${BASE_URL}/auth/logout`, {

                method: "POST",

                headers: {
                    Authorization: `Bearer ${token}`
                }

            });

        } catch (err) {

            console.warn("[Logout]", err);

        }

        localStorage.removeItem("token");

        window.location.href = "login.html";

    });

}