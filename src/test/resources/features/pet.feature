Feature: Pet registration

  Background:
    Given the user is on the registration page
    And the user registers as a pet owner with valid data
    And the user logs in with the registered credentials
    And the user opens the pet registration page

  Scenario: Register a pet successfully
    When the user fills the pet form with valid data
    And submits the pet registration
    Then the system should display a pet registration success message

  Scenario: Register a pet with a name that exceeds the maximum length
    When the user enters a pet name longer than 90 characters
    Then the name field should contain only 90 characters

  Scenario: Register a pet without a name
    When the user leaves the pet name empty
    And submits the pet registration
    Then the system should display a required name error message

  Scenario: Register a pet without selecting a species
    When the user fills the form without selecting a species
    And submits the pet registration
    Then the system should display a required species error message

  Scenario: Register a pet without selecting a size
    When the user fills the form without selecting a size
    And submits the pet registration
    Then the system should display a required size error message

  Scenario: Register a pet without informing the age
    When the user fills the form without informing the age
    And submits the pet registration
    Then the system should remain on the pet registration page

  Scenario: Register a pet with an invalid age
    When the user enters an age greater than the allowed limit
    And submits the pet registration
    Then the system should display an invalid age error message

  Scenario: Register a pet with observations exceeding the maximum length
    When the user enters observations longer than 500 characters
    And submits the pet registration
    Then the system should display an observations length error message


  Scenario: Register multiple pets successfully
    When the user registers a pet with valid data
    And the user registers another pet with valid data
    Then both pets should be successfully registered
