Feature: User registration

  Background:
    Given the user is on the registration page

  Scenario: Successful registration
    When the user submits valid registration data
    And clicks the register button
    Then the account should be created successfully
    And the user should be redirected to the login page


  Scenario: Registration with an already registered email
    Given a registered user exists
    When the user submits registration data with an existing email
    And clicks the register button
    Then the system should display an email already registered error


  Scenario: Registration with an invalid email format
    When the user enters an invalid email address
    And clicks the register button
    Then the system should display an email validation error


  Scenario: Registration without required fields
    When the user submits the registration form with empty required fields
    And clicks the register button
    Then the system should display required field validation errors


  Scenario: Registration with an invalid password
    When the user enters a password that does not meet security requirements
    And clicks the register button
    Then the system should display a password validation error


  Scenario: Registration with password exceeding maximum length
    When the user enters a password longer than 20 characters
    Then the password field should contain only 20 characters


  Scenario: Registration with name exceeding maximum length
    When the user enters a name longer than 100 characters
    Then the name field should contain only 100 characters

  Scenario: Registration with invalid CPF format
    When the user enters an invalid CPF
    And clicks the register button
    Then the system should display a CPF validation error


  Scenario: Registration with invalid date of birth
    When the user enters an invalid date of birth
    And clicks the register button
    Then the system should display a date of birth validation error


  Scenario: Registration with future date of birth
    When the user enters a future birth date
    And clicks the register button
    Then the system should display a date of birth validation error


  Scenario: Registration with underage user
    When the user enters a birth date indicating an age below the minimum allowed
    And clicks the register button
    Then the system should display a date of birth validation error


  Scenario: Registration without selecting a profile type
    When the user does not select a profile type
    And clicks the register button
    Then the system should display a profile selection error


  Scenario: Registration with invalid phone number
    When the user enters an invalid phone number
    And clicks the register button
    Then the system should display a phone validation error


  Scenario: Registration with invalid CEP
    When the user enters an invalid CEP
    And clicks the register button
    Then the system should display a CEP validation error


  Scenario: Registration with incomplete address
    When the user submits registration data without completing the address
    And clicks the register button
    Then the system should display address validation errors


  Scenario: Registration with state code exceeding maximum length
    When the user enters a state code longer than 2 characters
    Then the state field should contain only 2 characters


  Scenario: Registration with address number exceeding maximum length
    When the user enters an address number longer than 5 digits
    Then the address number field should contain only 5 digits


  Scenario: User cancels registration
    When the user clicks "Já possuo uma conta"
    Then the user should be redirected to the login page