document.addEventListener("DOMContentLoaded", async () => {

    const token = localStorage.getItem("token");
    if (!token) {
        window.location.href = "login.html";
        return;
    }

    const MAX_PHOTO_SIZE = 2 * 1024 * 1024; // 2MB
    const form = document.getElementById("petOwnerProfileForm");
    const inputNome = document.getElementById("name");
    const inputEmail = document.getElementById("email");
    const inputTelefone = document.getElementById("phone");
    const inputFoto = document.getElementById("photo");
    const photoError = document.getElementById("photoError");
    const preview = document.getElementById("preview");
    const submitBtn = form?.querySelector("button[type='submit']");

    // Controla se o tutor já tem perfil (editar) ou não (criar)
    let perfilExistente = false;
    let perfilId = null;

    const showPhotoError = message => {
        if (photoError) {
            photoError.textContent = message;
            photoError.style.display = message ? "block" : "none";
        }
    };

    // Mensagem inline do formulário (sucesso/erro), no lugar de alert()
    let formMessage = document.getElementById("formMessage");
    if (!formMessage && form) {
        formMessage = document.createElement("p");
        formMessage.id = "formMessage";
        formMessage.className = "form-message";
        form.appendChild(formMessage);
    }

    const showFormMessage = (message, type = "info") => {
        if (!formMessage) return;

        formMessage.textContent = message;
        formMessage.className = message
            ? `form-message show ${type}`
            : "form-message";
    };

    // Carrega os dados do tutor, se existirem
    try {
        const response = await fetch(`${BASE_URL}/petowners/me`, {
            headers: { Authorization: `Bearer ${token}` }
        });

        if (response.status === 401 || response.status === 403) {
            localStorage.removeItem("token");
            window.location.href = "login.html";
            return;
        }

        if (response.status === 404) {
            // Tutor ainda não tem perfil: formulário fica em modo "criar"
            perfilExistente = false;
            if (preview) preview.src = "../assets/image.png";
            if (submitBtn) submitBtn.textContent = "Criar Perfil";
        } else if (response.ok) {
            const tutor = await response.json();

            perfilExistente = true;
            perfilId = tutor.id;

            if (inputNome) inputNome.value = tutor.name || tutor.nome || "";
            if (inputEmail) inputEmail.value = tutor.email || "";
            if (inputTelefone) inputTelefone.value = tutor.phone || tutor.telefone || "";

            if (submitBtn) submitBtn.textContent = "Salvar";

            if (tutor.id) {
                try {
                    const photoResponse = await fetch(`${BASE_URL}/users/${tutor.id}/photo`, {
                        headers: { Authorization: `Bearer ${token}` }
                    });
                    if (photoResponse.ok) {
                        const blob = await photoResponse.blob();
                        if (preview) preview.src = URL.createObjectURL(blob);
                    } else if (preview) {
                        preview.src = "../assets/image.png";
                    }
                } catch (err) {
                    console.warn("Não foi possível carregar a foto do tutor:", err);
                    if (preview) preview.src = "../assets/image.png";
                }
            } else if (preview) {
                preview.src = "../assets/image.png";
            }
        } else {
            // Resposta inesperada da API
            if (preview) preview.src = "../assets/image.png";
        }
    } catch (e) {
        console.error(e);
        if (preview) preview.src = "../assets/image.png";
    }

    // Preview da foto
    if (inputFoto) {
        inputFoto.addEventListener("change", () => {
            if (!inputFoto.files.length) {
                showPhotoError("");
                if (preview) preview.src = "../assets/image.png";
                return;
            }

            const file = inputFoto.files[0];
            if (file.size > MAX_PHOTO_SIZE) {
                showPhotoError("A imagem deve ter no máximo 2MB.");
                if (preview) preview.src = "../assets/image.png";
                return;
            }

            showPhotoError("");
            if (preview) preview.src = URL.createObjectURL(file);
        });
    }

    // Salvar (cria ou edita, dependendo se o perfil já existe)
    if (form) {
        form.addEventListener("submit", async (e) => {
            e.preventDefault();

            showFormMessage("");

            const formData = new FormData();
            formData.append("name", inputNome.value);
            formData.append("email", inputEmail.value);
            formData.append("phone", inputTelefone.value);

            if (inputFoto.files.length) {
                const file = inputFoto.files[0];
                if (file.size > MAX_PHOTO_SIZE) {
                    showPhotoError("A imagem deve ter no máximo 2MB.");
                    return;
                }
                showPhotoError("");
                formData.append("photo", file);
            }

            try {
                const response = await fetch(`${BASE_URL}/petowners/profile`, {
                    method: "PUT",
                    headers: { Authorization: `Bearer ${token}` },
                    body: formData
                });

                if (response.ok) {
                    showFormMessage(
                        perfilExistente
                            ? "Perfil atualizado com sucesso!"
                            : "Perfil criado com sucesso!",
                        "success"
                    );
                    setTimeout(() => {
                        window.location.href = "petOwnerHome.html";
                    }, 1200);
                } else {
                    const erro = await response.text();
                    showFormMessage(erro || "Não foi possível salvar o perfil.", "error");
                }
            } catch (err) {
                console.error(err);
                showFormMessage("Erro ao conectar ao servidor.", "error");
            }
        });
    }
});