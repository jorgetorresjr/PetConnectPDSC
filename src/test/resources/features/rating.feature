Feature: Avaliação de atendimento

  Scenario: Avaliação realizada com sucesso para atendimento concluído
    Given existe um atendimento concluído disponível para avaliação
    When o tutor envia uma avaliação com nota 5 e comentário "Excelente atendimento"
    Then a avaliação deve ser registrada com sucesso
    And a avaliação deve aparecer no perfil do pet sitter

  Scenario: Avaliação duplicada deve ser bloqueada pelo sistema
    Given o tutor já realizou uma avaliação para um atendimento concluído
    When o tutor tenta enviar uma segunda avaliação para o mesmo atendimento
    Then o sistema deve retornar erro de avaliação duplicada

  Scenario: Avaliar atendimento não finalizado deve ser impedido
    Given existe um agendamento em status pendente
    When o tutor tenta avaliar o agendamento não finalizado
    Then o sistema deve retornar erro de serviço não finalizado

  Scenario: Nota abaixo do mínimo permitido deve ser rejeitada
    Given existe um atendimento concluído disponível para avaliação
    When o tutor envia uma avaliação com nota 0
    Then o sistema deve retornar erro de nota inválida

  Scenario: Nota acima do máximo permitido deve ser rejeitada
    Given existe um atendimento concluído disponível para avaliação
    When o tutor envia uma avaliação com nota 6
    Then o sistema deve retornar erro de nota inválida
