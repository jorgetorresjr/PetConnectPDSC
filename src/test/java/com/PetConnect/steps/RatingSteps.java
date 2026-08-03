package com.PetConnect.steps;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.cucumber.java.en.*;
import org.junit.jupiter.api.Assertions;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDate;
import java.util.UUID;

public class RatingSteps {

    private static final String BASE_URL = "http://localhost:8080";
    private static final String ADMIN_EMAIL = "admin@petconnect.com";
    private static final String ADMIN_PASSWORD = "Admin@123";
    private static final ObjectMapper objectMapper = new ObjectMapper();

    private final HttpClient httpClient = HttpClient.newHttpClient();

    private String petOwnerToken;
    private Long concludedAppointmentId;
    private Long petSitterId;
    private Long pendingAppointmentId;
    private int lastStatusCode;
    private String lastResponseBody;

    @Given("existe um atendimento concluído disponível para avaliação")
    public void setupConcludedAppointmentForRating() throws Exception {
        setupConcludedAppointment();
    }

    @Given("o tutor já realizou uma avaliação para um atendimento concluído")
    public void setupConcludedAppointmentWithExistingRating() throws Exception {
        setupConcludedAppointment();
        String body = String.format(
                "{\"appointmentId\": %d, \"grade\": 4, \"comment\": \"Primeira avaliação\"}",
                concludedAppointmentId
        );
        post("/ratings", body, petOwnerToken);
    }

    @Given("existe um agendamento em status pendente")
    public void setupPendingAppointment() throws Exception {
        String poEmail = "po_" + UUID.randomUUID().toString().substring(0, 8) + "@test.com";
        String psEmail = "ps_" + UUID.randomUUID().toString().substring(0, 8) + "@test.com";
        String password = "Test@123";

        registerUser(poEmail, password, "PO");
        registerUser(psEmail, password, "PS");

        petOwnerToken = login(poEmail, password);
        String petSitterToken = login(psEmail, password);

        Long serviceId = createServiceAsAdmin();
        petSitterId = getPetSitterId(petSitterToken);
        associateService(petSitterToken, serviceId);

        Long petId = createPet(petOwnerToken);
        pendingAppointmentId = createAppointment(petOwnerToken, petId, petSitterId, serviceId);
    }

    @When("o tutor envia uma avaliação com nota {int} e comentário {string}")
    public void sendRatingWithNoteAndComment(int grade, String comment) throws Exception {
        String body = String.format(
                "{\"appointmentId\": %d, \"grade\": %d, \"comment\": \"%s\"}",
                concludedAppointmentId, grade, comment
        );
        HttpResponse<String> response = post("/ratings", body, petOwnerToken);
        lastStatusCode = response.statusCode();
        lastResponseBody = response.body();
    }

    @When("o tutor envia uma avaliação com nota {int}")
    public void sendRatingWithNote(int grade) throws Exception {
        String body = String.format(
                "{\"appointmentId\": %d, \"grade\": %d}",
                concludedAppointmentId, grade
        );
        HttpResponse<String> response = post("/ratings", body, petOwnerToken);
        lastStatusCode = response.statusCode();
        lastResponseBody = response.body();
    }

    @When("o tutor tenta enviar uma segunda avaliação para o mesmo atendimento")
    public void sendDuplicateRating() throws Exception {
        String body = String.format(
                "{\"appointmentId\": %d, \"grade\": 3}",
                concludedAppointmentId
        );
        HttpResponse<String> response = post("/ratings", body, petOwnerToken);
        lastStatusCode = response.statusCode();
        lastResponseBody = response.body();
    }

    @When("o tutor tenta avaliar o agendamento não finalizado")
    public void tryToRatePendingAppointment() throws Exception {
        String body = String.format(
                "{\"appointmentId\": %d, \"grade\": 5}",
                pendingAppointmentId
        );
        HttpResponse<String> response = post("/ratings", body, petOwnerToken);
        lastStatusCode = response.statusCode();
        lastResponseBody = response.body();
    }

    @Then("a avaliação deve ser registrada com sucesso")
    public void verifyRatingRegistered() {
        Assertions.assertEquals(200, lastStatusCode,
                "Esperado 200, mas foi " + lastStatusCode + ". Resposta: " + lastResponseBody);
    }

    @Then("a avaliação deve aparecer no perfil do pet sitter")
    public void verifyRatingInPetSitterProfile() throws Exception {
        HttpResponse<String> response = get("/ratings/petsitter/" + petSitterId, petOwnerToken);
        Assertions.assertEquals(200, response.statusCode());
        JsonNode json = objectMapper.readTree(response.body());
        Assertions.assertTrue(json.get("totalAvaliacoes").asLong() >= 1,
                "Esperado pelo menos 1 avaliação no perfil. Resposta: " + response.body());
        Assertions.assertNotNull(json.get("mediaAvaliacoes"),
                "Esperado campo mediaAvaliacoes no perfil.");
    }

    @Then("o sistema deve retornar erro de avaliação duplicada")
    public void verifyDuplicateRatingError() {
        Assertions.assertEquals(400, lastStatusCode,
                "Esperado status 400, mas foi " + lastStatusCode);
        Assertions.assertTrue(lastResponseBody.contains("já foi avaliado"),
                "Esperado mensagem de avaliação duplicada. Resposta: " + lastResponseBody);
    }

    @Then("o sistema deve retornar erro de serviço não finalizado")
    public void verifyNotConcludedError() {
        Assertions.assertEquals(400, lastStatusCode,
                "Esperado status 400, mas foi " + lastStatusCode);
        Assertions.assertTrue(lastResponseBody.contains("concluídos"),
                "Esperado mensagem de serviço não finalizado. Resposta: " + lastResponseBody);
    }

    @Then("o sistema deve retornar erro de nota inválida")
    public void verifyInvalidGradeError() {
        Assertions.assertEquals(400, lastStatusCode,
                "Esperado status 400, mas foi " + lastStatusCode);
        Assertions.assertTrue(lastResponseBody.contains("nota"),
                "Esperado mensagem de nota inválida. Resposta: " + lastResponseBody);
    }

    // ==================== HELPERS ====================

    private void setupConcludedAppointment() throws Exception {
        String poEmail = "po_" + UUID.randomUUID().toString().substring(0, 8) + "@test.com";
        String psEmail = "ps_" + UUID.randomUUID().toString().substring(0, 8) + "@test.com";
        String password = "Test@123";

        registerUser(poEmail, password, "PO");
        registerUser(psEmail, password, "PS");

        petOwnerToken = login(poEmail, password);
        String petSitterToken = login(psEmail, password);

        Long serviceId = createServiceAsAdmin();
        petSitterId = getPetSitterId(petSitterToken);
        associateService(petSitterToken, serviceId);

        Long petId = createPet(petOwnerToken);
        Long appointmentId = createAppointment(petOwnerToken, petId, petSitterId, serviceId);

        updateAppointmentStatus(petSitterToken, appointmentId, "ACEITO");
        updateAppointmentStatus(petSitterToken, appointmentId, "EM_ANDAMENTO");
        updateAppointmentStatus(petSitterToken, appointmentId, "CONCLUIDO");

        concludedAppointmentId = appointmentId;
    }

    private void registerUser(String email, String password, String role) throws Exception {
        String body = String.format("""
                {
                    "name": "Usuario Teste",
                    "email": "%s",
                    "password": "%s",
                    "cpf": "529.982.247-25",
                    "phone": "11999999999",
                    "birthDate": "1990-01-01",
                    "role": "%s",
                    "address": {
                        "street": "Rua Teste",
                        "neighborhood": "Bairro Teste",
                        "number": 123,
                        "cep": "01001-000",
                        "city": "São Paulo",
                        "state": "SP"
                    }
                }
                """, email, password, role);
        post("/auth/register", body, null);
    }

    private String login(String email, String password) throws Exception {
        String body = String.format("{\"email\": \"%s\", \"senha\": \"%s\"}", email, password);
        HttpResponse<String> response = post("/auth/login", body, null);
        JsonNode json = objectMapper.readTree(response.body());
        return json.get("token").asText();
    }

    private Long createServiceAsAdmin() throws Exception {
        String adminToken = login(ADMIN_EMAIL, ADMIN_PASSWORD);
        String nome = "Servico_" + UUID.randomUUID().toString().substring(0, 8);
        String body = String.format(
                "{\"nome\": \"%s\", \"descricao\": \"Servico de teste para avaliacao\", \"precoBase\": 50.0}",
                nome
        );
        HttpResponse<String> response = post("/services/admin", body, adminToken);
        JsonNode json = objectMapper.readTree(response.body());
        return json.get("id").asLong();
    }

    private Long getPetSitterId(String token) throws Exception {
        HttpResponse<String> response = get("/petsitters/me", token);
        JsonNode json = objectMapper.readTree(response.body());
        return json.get("id").asLong();
    }

    private void associateService(String petSitterToken, Long serviceId) throws Exception {
        String url = BASE_URL + "/petsitters/profile?specialty=Especialista+em+pets&servicesIds=" + serviceId;
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Authorization", "Bearer " + petSitterToken)
                .PUT(HttpRequest.BodyPublishers.noBody())
                .build();
        httpClient.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private Long createPet(String petOwnerToken) throws Exception {
        String formBody = "nome=Rex&especie=Cachorro&raca=Labrador&idade=3";
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/pets"))
                .header("Authorization", "Bearer " + petOwnerToken)
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(formBody))
                .build();
        httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        HttpResponse<String> myPets = get("/pets/my", petOwnerToken);
        JsonNode petsArray = objectMapper.readTree(myPets.body());
        long maxId = 0;
        for (JsonNode pet : petsArray) {
            long petId = pet.get("id").asLong();
            if (petId > maxId) maxId = petId;
        }
        return maxId;
    }

    private Long createAppointment(String petOwnerToken, Long petId, Long petSitterId, Long serviceId) throws Exception {
        String futureDate = LocalDate.now().plusDays(5).toString();
        String body = String.format(
                "{\"petId\": %d, \"petSitterId\": %d, \"serviceId\": %d, \"serviceDate\": \"%s\", \"serviceTime\": \"10:00\"}",
                petId, petSitterId, serviceId, futureDate
        );
        HttpResponse<String> response = post("/appointments", body, petOwnerToken);
        JsonNode json = objectMapper.readTree(response.body());
        return json.get("id").asLong();
    }

    private void updateAppointmentStatus(String token, Long appointmentId, String status) throws Exception {
        String url = BASE_URL + "/appointments/" + appointmentId + "/status?status=" + status;
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Authorization", "Bearer " + token)
                .PUT(HttpRequest.BodyPublishers.noBody())
                .build();
        httpClient.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> post(String path, String body, String token) throws Exception {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + path))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body != null ? body : ""));
        if (token != null) {
            builder.header("Authorization", "Bearer " + token);
        }
        return httpClient.send(builder.build(), HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> get(String path, String token) throws Exception {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + path))
                .GET();
        if (token != null) {
            builder.header("Authorization", "Bearer " + token);
        }
        return httpClient.send(builder.build(), HttpResponse.BodyHandlers.ofString());
    }
}
