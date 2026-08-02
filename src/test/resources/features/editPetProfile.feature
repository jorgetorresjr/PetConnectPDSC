Feature: Edit pet profile

  Background:
    Given the user is registered as a pet owner
    And the user is logged in
    And the user has a registered pet
    And the user is on the pet profile page


  Scenario: Edit a pet successfully
    When the user opens the pet edit page
    And updates the pet information with valid data
    And submits the changes
    Then the system should display a pet update success message


  Scenario: Edit only the pet name
    When the user opens the pet edit page
    And changes only the pet name
    And submits the changes
    Then the system should display a pet update success message


  Scenario: Edit pet without changing any information
    When the user opens the pet edit page
    And submits the form without changing data
    Then the system should display a pet update success message


  Scenario: Edit pet with name exceeding maximum length
    When the user opens the pet edit page
    And enters a pet name longer than 90 characters
    Then the name field should contain only 90 characters


  Scenario: Edit pet with name shorter than minimum length
    When the user opens the pet edit page
    And enters a pet name with less than 2 characters
    And submits the changes
    Then the system should display a name validation error message


  Scenario: Edit pet with empty name
    When the user opens the pet edit page
    And removes the pet name
    And submits the changes
    Then the system should display a required name error message


  Scenario: Edit pet with numbers in the name
    When the user opens the pet edit page
    And enters a pet name containing numbers
    And submits the changes
    Then the system should display a name format error message


  Scenario: Edit pet with negative age
    When the user opens the pet edit page
    And enters a negative age
    And submits the changes
    Then the system should display an invalid age error message


  Scenario: Edit pet with age above maximum allowed value
    When the user opens the pet edit page
    And enters an age greater than 50
    And submits the changes
    Then the system should display an age validation error message


  Scenario: Edit pet with observations exceeding maximum length
    When the user opens the pet edit page
    And enters observations longer than 500 characters
    Then the observations field should contain only 500 characters


  Scenario: Cancel pet editing
    When the user opens the pet edit page
    And changes the pet information
    And cancels the operation
    Then the pet information should remain unchanged
