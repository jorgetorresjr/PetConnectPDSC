/* ===========================
   CONFIGURAÇÃO
=========================== */

const BASE_URL = "http://localhost:8080";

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
   INICIALIZAÇÃO
=========================== */

document.addEventListener("DOMContentLoaded", () => {

    document
        .getElementById("closeModal")
        ?.addEventListener("click", closeModal);

    document
        .getElementById("btnCloseModal")
        ?.addEventListener("click", closeModal);

    document
        .getElementById("modalMessage")
        ?.addEventListener("click", (e) => {

            if (e.target.id === "modalMessage") {
                closeModal();
            }

        });

    document
        .getElementById("addressNumber")
        ?.addEventListener("input", function () {

            if (this.value.length > 5) {
                this.value = this.value.slice(0, 5);
            }

        });

    document
        .getElementById("form-register")
        ?.addEventListener("submit", realizarCadastro);

});

/* ===========================
   CADASTRO
=========================== */

async function realizarCadastro(e) {

    e.preventDefault();

    const erroDiv = document.getElementById("register-errors");

    erroDiv.classList.add("hidden");
    erroDiv.textContent = "";

    let rawCep = document
        .getElementById("addressCep")
        .value
        .replace(/\D/g, "");

    if (rawCep.length === 8) {

        rawCep = rawCep.replace(
            /(\d{5})(\d{3})/,
            "$1-$2"
        );

    }

    const numero = document.getElementById("addressNumber").value;

    const body = {

        name: document.getElementById("name").value.trim(),

        email: document
            .getElementById("emailRegister")
            .value
            .trim(),

        password: document
            .getElementById("passwordRegister")
            .value,

        cpf: document
            .getElementById("cpfRegister")
            .value,

        birthDate: document
            .getElementById("birthDateRegister")
            .value,

        phone: document
            .getElementById("phoneRegister")
            .value,

        role: document
            .getElementById("roleRegister")
            .value,

        address: {

            street: document
                .getElementById("addressStreet")
                .value,

            number: numero
                ? parseInt(numero, 10)
                : null,

            complement: document
                .getElementById("addressComplement")
                .value,

            neighborhood: document
                .getElementById("addressNeighborhood")
                .value,

            city: document
                .getElementById("addressCity")
                .value,

            state: document
                .getElementById("addressState")
                .value,

            cep: rawCep

        }

    };

    try {

        const response = await fetch(
            `${BASE_URL}/auth/register`,
            {

                method: "POST",

                headers: {
                    "Content-Type": "application/json"
                },

                body: JSON.stringify(body)

            }
        );

        console.log("Status:", response.status);

        if (response.ok) {

            showModal(
                "Cadastro realizado!",
                "Sua conta foi criada com sucesso.",
                "success"
            );

            setTimeout(() => {

                window.location.href = "login.html";

            }, 2000);

            return;

        }

        let mensagens = [];

        const traducaoCampos = {

            phone: "Telefone",
            password: "Senha",
            name: "Nome",
            email: "E-mail",
            cpf: "CPF",
            birthDate: "Data de nascimento",
            role: "Perfil",

            "address.street": "Logradouro",
            "address.number": "Número",
            "address.complement": "Complemento",
            "address.neighborhood": "Bairro",
            "address.city": "Cidade",
            "address.state": "Estado",
            "address.cep": "CEP"

        };

        const contentType = response.headers.get("content-type");

        if (
            contentType &&
            contentType.includes("application/json")
        ) {

            const data = await response.json();

            if (Array.isArray(data.errors)) {

                mensagens = data.errors.map((erro) => {

                    const campo =
                        traducaoCampos[erro.field] ??
                        erro.field;

                    return `• ${campo}: ${erro.defaultMessage}`;

                });

            } else if (data.message) {

                mensagens.push(data.message);

            }

        } else {

            const texto = await response.text();

            mensagens.push(
                texto || "Erro ao realizar cadastro."
            );

        }

        erroDiv.textContent = mensagens.join("\n");
        erroDiv.classList.remove("hidden");

    } catch (erro) {

        console.error(erro);

        showModal(
            "Erro",
            "Não foi possível conectar ao servidor.",
            "error"
        );

    }

}