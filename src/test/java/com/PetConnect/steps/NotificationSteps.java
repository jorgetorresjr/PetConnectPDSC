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

public class NotificationSteps {

    private static final String BASE_URL = "http://localhost:8080";
    private static final String ADMIN_EMAIL = "admin@petconnect.com";
    private static final String ADMIN_PASSWORD = "Admin@123";
    private static final ObjectMapper objectMapper = new ObjectMapper();

    private final HttpClient httpClient = HttpClient.newHttpClient();

    private String petOwnerToken;
    private String petSitterToken;
    private Long petSitterId;
    private Long preparedServiceId;
    private Long appointmentId;
    private Long notificationId;
    private String secondUserToken;
    private int lastStatusCode;
    private String lastResponseBody;

    // ==================== GIVEN ====================

    @Given("um tutor e um pet sitter estão cadastrados com um serviço associado")
    public void setupUsersWithService() throws Exception {
        String[] ctx = createUsersWithService();
        petOwnerToken  = ctx[0];
        petSitterToken = ctx[1];
        petSitterId    = Long.parseLong(ctx[2]);
        preparedServiceId = Long.parseLong(ctx[3]);
        appointmentId  = null;
    }

    @Given("existe um agendamento pendente entre tutor e pet sitter")
    public void setupPendingAppointment() throws Exception {
        String[] ctx = createUsersWithService();
        petOwnerToken  = ctx[0];
        petSitterToken = ctx[1];
        petSitterId    = Long.parseLong(ctx[2]);
        Long serviceId = Long.parseLong(ctx[3]);

        Long petId = createPet(petOwnerToken);
        appointmentId  = createAppointment(petOwnerToken, petId, petSitterId, serviceId);
    }

    @Given("o tutor possui notificações registradas")
    public void setupTutorWithNotifications() throws Exception {
        String[] ctx = createUsersWithService();
        petOwnerToken  = ctx[0];
        petSitterToken = ctx[1];
        petSitterId    = Long.parseLong(ctx[2]);
        Long serviceId = Long.parseLong(ctx[3]);

        Long petId = createPet(petOwnerToken);
        appointmentId  = createAppointment(petOwnerToken, petId, petSitterId, serviceId);
        // Alterar status gera notificação STATUS_ALTERADO para o tutor
        updateAppointmentStatus(petSitterToken, appointmentId, "ACEITO");
    }

    @Given("dois usuários possuem notificações distintas")
    public void setupTwoUsersWithNotifications() throws Exception {
        String[] ctx = createUsersWithService();
        petOwnerToken  = ctx[0];
        petSitterToken = ctx[1];
        petSitterId    = Long.parseLong(ctx[2]);
        Long serviceId = Long.parseLong(ctx[3]);

        Long petId = createPet(petOwnerToken);
        appointmentId  = createAppointment(petOwnerToken, petId, petSitterId, serviceId);
        updateAppointmentStatus(petSitterToken, appointmentId, "ACEITO");

        // Segundo usuário independente (tentará acesso indevido)
        String secondEmail = "po2_" + UUID.randomUUID().toString().substring(0, 8) + "@test.com";
        registerUser(secondEmail, "Test@123", "PO");
        secondUserToken = login(secondEmail, "Test@123");

        // Capturar ID de uma notificação do tutor original
        HttpResponse<String> resp = get("/notifications", petOwnerToken);
        JsonNode array = objectMapper.readTree(resp.body());
        Assertions.assertTrue(array.isArray() && array.size() > 0,
                "Tutor deveria ter ao menos uma notificação para o teste de segurança. Resposta: " + resp.body());
        notificationId = array.get(0).get("id").asLong();
    }

    // ==================== WHEN ====================

    @When("o tutor registra uma solicitação de serviço")
    public void tutorRegistersAppointment() throws Exception {
        // Usa os usuários e serviço já preparados no @Given
        Long petId = createPet(petOwnerToken);
        appointmentId = createAppointment(petOwnerToken, petId, petSitterId, preparedServiceId);
    }

    @When("o pet sitter altera o status do agendamento")
    public void petSitterChangesStatus() throws Exception {
        updateAppointmentStatus(petSitterToken, appointmentId, "ACEITO");
    }

    @When("o tutor consulta todas as suas notificações")
    public void tutorListsAllNotifications() throws Exception {
        HttpResponse<String> response = get("/notifications", petOwnerToken);
        lastStatusCode  = response.statusCode();
        lastResponseBody = response.body();
    }

    @When("o tutor consulta as notificações pendentes")
    public void tutorListsPendingNotifications() throws Exception {
        HttpResponse<String> response = get("/notifications/pending", petOwnerToken);
        lastStatusCode  = response.statusCode();
        lastResponseBody = response.body();
    }

    @When("o tutor consulta o contador de notificações")
    public void tutorGetsUnreadCount() throws Exception {
        HttpResponse<String> response = get("/notifications/count", petOwnerToken);
        lastStatusCode  = response.statusCode();
        lastResponseBody = response.body();
    }

    @When("o tutor marca uma notificação como lida")
    public void tutorMarksNotificationAsRead() throws Exception {
        HttpResponse<String> listResp = get("/notifications", petOwnerToken);
        JsonNode array = objectMapper.readTree(listResp.body());
        Assertions.assertTrue(array.isArray() && array.size() > 0,
                "Tutor deveria ter ao menos uma notificação para marcar como lida");
        notificationId = array.get(0).get("id").asLong();

        HttpResponse<String> response = patch("/notifications/" + notificationId + "/read", petOwnerToken);
        lastStatusCode  = response.statusCode();
        lastResponseBody = response.body();
    }

    @When("um usuário tenta marcar como lida uma notificação do outro")
    public void secondUserTriesToMarkOthersNotification() throws Exception {
        HttpResponse<String> response = patch("/notifications/" + notificationId + "/read", secondUserToken);
        lastStatusCode  = response.statusCode();
        lastResponseBody = response.body();
    }

    // ==================== THEN ====================

    @Then("o pet sitter deve receber uma nova notificação")
    public void petSitterReceivesNotification() throws Exception {
        HttpResponse<String> response = get("/notifications", petSitterToken);
        Assertions.assertEquals(200, response.statusCode());
        JsonNode array = objectMapper.readTree(response.body());
        Assertions.assertTrue(array.isArray() && array.size() > 0,
                "Pet sitter deveria ter recebido ao menos uma notificação. Resposta: " + response.body());
    }

    @Then("a notificação do pet sitter deve estar pendente de leitura")
    public void petSitterNotificationIsUnread() throws Exception {
        HttpResponse<String> response = get("/notifications/pending", petSitterToken);
        Assertions.assertEquals(200, response.statusCode());
        JsonNode array = objectMapper.readTree(response.body());
        Assertions.assertTrue(array.isArray() && array.size() > 0,
                "Pet sitter deveria ter notificações pendentes. Resposta: " + response.body());
        Assertions.assertFalse(array.get(0).get("lida").asBoolean(),
                "A notificação deveria estar marcada como não lida");
    }

    @Then("o tutor deve receber uma notificação de alteração de status")
    public void tutorReceivesStatusChangeNotification() throws Exception {
        HttpResponse<String> response = get("/notifications", petOwnerToken);
        Assertions.assertEquals(200, response.statusCode());
        JsonNode array = objectMapper.readTree(response.body());
        Assertions.assertTrue(array.isArray() && array.size() > 0,
                "Tutor deveria ter ao menos uma notificação. Resposta: " + response.body());

        boolean hasStatusNotification = false;
        for (JsonNode n : array) {
            if ("STATUS_ALTERADO".equals(n.get("tipo").asText())) {
                hasStatusNotification = true;
                break;
            }
        }
        Assertions.assertTrue(hasStatusNotification,
                "Tutor deveria ter notificação do tipo STATUS_ALTERADO");
    }

    @Then("a lista de notificações deve ser retornada com sucesso")
    public void listReturnedSuccessfully() throws Exception {
        Assertions.assertEquals(200, lastStatusCode,
                "Esperado 200, mas foi " + lastStatusCode + ". Resposta: " + lastResponseBody);
        JsonNode array = objectMapper.readTree(lastResponseBody);
        Assertions.assertTrue(array.isArray(), "Resposta deveria ser um array de notificações");
    }

    @Then("apenas notificações não lidas devem ser retornadas")
    public void onlyUnreadNotificationsReturned() throws Exception {
        Assertions.assertEquals(200, lastStatusCode,
                "Esperado 200, mas foi " + lastStatusCode);
        JsonNode array = objectMapper.readTree(lastResponseBody);
        Assertions.assertTrue(array.isArray(), "Resposta deveria ser um array");
        for (JsonNode n : array) {
            Assertions.assertFalse(n.get("lida").asBoolean(),
                    "Notificação na lista de pendentes não deveria estar marcada como lida");
        }
    }

    @Then("deve retornar a quantidade de notificações não lidas")
    public void unreadCountReturned() throws Exception {
        Assertions.assertEquals(200, lastStatusCode,
                "Esperado 200, mas foi " + lastStatusCode);
        JsonNode json = objectMapper.readTree(lastResponseBody);
        Assertions.assertNotNull(json.get("naoLidas"), "Resposta deveria conter campo 'naoLidas'");
        Assertions.assertNotNull(json.get("possuiPendentes"), "Resposta deveria conter campo 'possuiPendentes'");
        Assertions.assertTrue(json.get("naoLidas").asLong() > 0,
                "Tutor deveria ter ao menos uma notificação não lida");
    }

    @Then("a notificação deve permanecer no histórico")
    public void notificationRemainsInHistory() throws Exception {
        Assertions.assertEquals(200, lastStatusCode,
                "Esperado 200 ao marcar como lida, mas foi " + lastStatusCode + ". Resposta: " + lastResponseBody);
        HttpResponse<String> listResp = get("/notifications", petOwnerToken);
        JsonNode array = objectMapper.readTree(listResp.body());
        boolean found = false;
        for (JsonNode n : array) {
            if (n.get("id").asLong() == notificationId) {
                found = true;
                break;
            }
        }
        Assertions.assertTrue(found,
                "Notificação marcada como lida deveria permanecer no histórico");
    }

    @Then("a notificação deve estar marcada como lida")
    public void notificationMarkedAsRead() throws Exception {
        HttpResponse<String> listResp = get("/notifications", petOwnerToken);
        JsonNode array = objectMapper.readTree(listResp.body());
        for (JsonNode n : array) {
            if (n.get("id").asLong() == notificationId) {
                Assertions.assertTrue(n.get("lida").asBoolean(),
                        "Notificação deveria estar marcada como lida");
                return;
            }
        }
        Assertions.fail("Notificação não encontrada no histórico após marcar como lida");
    }

    @Then("o sistema deve negar o acesso com status 403")
    public void accessDeniedWith403() {
        Assertions.assertEquals(403, lastStatusCode,
                "Esperado 403, mas foi " + lastStatusCode + ". Resposta: " + lastResponseBody);
    }

    // ==================== HELPERS ====================

    /**
     * Cria PetOwner, PetSitter, serviço e associa ao PetSitter.
     * Retorna: [poToken, psToken, petSitterId, serviceId]
     */
    private String[] createUsersWithService() throws Exception {
        String poEmail = "po_" + UUID.randomUUID().toString().substring(0, 8) + "@test.com";
        String psEmail = "ps_" + UUID.randomUUID().toString().substring(0, 8) + "@test.com";
        String password = "Test@123";

        registerUser(poEmail, password, "PO");
        registerUser(psEmail, password, "PS");

        String poToken = login(poEmail, password);
        String psToken = login(psEmail, password);

        Long serviceId = createServiceAsAdmin();
        Long psId      = getPetSitterId(psToken);
        associateService(psToken, serviceId);

        return new String[]{poToken, psToken, String.valueOf(psId), String.valueOf(serviceId)};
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
                "{\"nome\": \"%s\", \"descricao\": \"Servico de teste\", \"precoBase\": 50.0}", nome);
        HttpResponse<String> response = post("/services/admin", body, adminToken);
        JsonNode json = objectMapper.readTree(response.body());
        return json.get("id").asLong();
    }

    private Long getPetSitterId(String token) throws Exception {
        HttpResponse<String> response = get("/petsitters/me", token);
        JsonNode json = objectMapper.readTree(response.body());
        return json.get("id").asLong();
    }

    private void associateService(String psToken, Long serviceId) throws Exception {
        String url = BASE_URL + "/petsitters/profile?specialty=Especialista+em+pets&servicesIds=" + serviceId;
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Authorization", "Bearer " + psToken)
                .PUT(HttpRequest.BodyPublishers.noBody())
                .build();
        httpClient.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private Long createPet(String poToken) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/pets"))
                .header("Authorization", "Bearer " + poToken)
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString("nome=Rex&especie=Cachorro&raca=Labrador&idade=3"))
                .build();
        httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        HttpResponse<String> myPets = get("/pets/my", poToken);
        JsonNode petsArray = objectMapper.readTree(myPets.body());
        long maxId = 0;
        for (JsonNode pet : petsArray) {
            long pid = pet.get("id").asLong();
            if (pid > maxId) maxId = pid;
        }
        return maxId;
    }

    private Long createAppointment(String poToken, Long petId, Long psId, Long serviceId) throws Exception {
        String futureDate = LocalDate.now().plusDays(5).toString();
        String body = String.format(
                "{\"petId\": %d, \"petSitterId\": %d, \"serviceId\": %d, \"serviceDate\": \"%s\", \"serviceTime\": \"10:00\"}",
                petId, psId, serviceId, futureDate
        );
        HttpResponse<String> response = post("/appointments", body, poToken);
        JsonNode json = objectMapper.readTree(response.body());
        return json.get("id").asLong();
    }

    private void updateAppointmentStatus(String token, Long apptId, String status) throws Exception {
        String url = BASE_URL + "/appointments/" + apptId + "/status?status=" + status;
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
        if (token != null) builder.header("Authorization", "Bearer " + token);
        return httpClient.send(builder.build(), HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> get(String path, String token) throws Exception {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + path))
                .GET();
        if (token != null) builder.header("Authorization", "Bearer " + token);
        return httpClient.send(builder.build(), HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> patch(String path, String token) throws Exception {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + path))
                .method("PATCH", HttpRequest.BodyPublishers.noBody());
        if (token != null) builder.header("Authorization", "Bearer " + token);
        return httpClient.send(builder.build(), HttpResponse.BodyHandlers.ofString());
    }
}
