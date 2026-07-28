// Salvar
if (form) {
    form.addEventListener("submit", async (e) => {
        e.preventDefault();

        const formData = new FormData();

        formData.append("phone", inputTelefone.value);
        formData.append("name", inputNome.value);

        if (inputFoto.files.length) {

            const file = inputFoto.files[0];

            if (file.size > MAX_PHOTO_SIZE) {
                showModal(
                    "Erro",
                    "A imagem deve ter no máximo 2MB.",
                    "error"
                );
                return;
            }

            showPhotoError("");
            formData.append("photo", file);
        }


        try {

            const response = await fetch(`${BASE_URL}/petowners/profile`, {
                method: "PUT",
                headers: {
                    Authorization: `Bearer ${token}`
                },
                body: formData
            });


            if (response.ok) {

                showModal(
                    "Sucesso",
                    "Perfil atualizado com sucesso!",
                    "success"
                );


                setTimeout(() => {
                    window.location.href = "petOwnerHome.html";
                }, 1500);


            } else {

                let mensagemErro = "Erro ao atualizar o perfil.";

                const contentType = response.headers.get("content-type");

                if (contentType && contentType.includes("application/json")) {

                    const data = await response.json();

                    mensagemErro =
                        data.message ||
                        data.error ||
                        mensagemErro;

                } else {

                    const texto = await response.text();

                    if (texto) {
                        mensagemErro = texto;
                    }
                }


                showModal(
                    "Erro",
                    mensagemErro,
                    "error"
                );
            }


        } catch (err) {

            console.error(err);

            showModal(
                "Erro",
                "Erro ao conectar ao servidor.",
                "error"
            );
        }

    });
}