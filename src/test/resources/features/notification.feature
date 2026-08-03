Feature: Notificações de eventos do sistema

  Scenario: Nova solicitação de serviço gera notificação para o pet sitter
    Given um tutor e um pet sitter estão cadastrados com um serviço associado
    When o tutor registra uma solicitação de serviço
    Then o pet sitter deve receber uma nova notificação
    And a notificação do pet sitter deve estar pendente de leitura

  Scenario: Alteração de status gera notificação para o tutor
    Given existe um agendamento pendente entre tutor e pet sitter
    When o pet sitter altera o status do agendamento
    Then o tutor deve receber uma notificação de alteração de status

  Scenario: Usuário visualiza todas as suas notificações
    Given o tutor possui notificações registradas
    When o tutor consulta todas as suas notificações
    Then a lista de notificações deve ser retornada com sucesso

  Scenario: Usuário consulta apenas notificações pendentes
    Given o tutor possui notificações registradas
    When o tutor consulta as notificações pendentes
    Then apenas notificações não lidas devem ser retornadas

  Scenario: Contador de notificações não lidas
    Given o tutor possui notificações registradas
    When o tutor consulta o contador de notificações
    Then deve retornar a quantidade de notificações não lidas

  Scenario: Marcar notificação como lida mantém no histórico
    Given o tutor possui notificações registradas
    When o tutor marca uma notificação como lida
    Then a notificação deve permanecer no histórico
    And a notificação deve estar marcada como lida

  Scenario: Usuário não pode acessar notificações de outro usuário
    Given dois usuários possuem notificações distintas
    When um usuário tenta marcar como lida uma notificação do outro
    Then o sistema deve negar o acesso com status 403
