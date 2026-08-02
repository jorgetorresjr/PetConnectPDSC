Feature: User login

  Scenario: Successful login
    Given a registered user exists
    And the user is on the login page
    When the user submits valid login credentials
    And clicks the login button
    Then the user should be redirected to the home page


  Scenario: Unsuccessful login with invalid credentials
    Given the user is on the login page
    When the user submits invalid login credentials
    And clicks the login button
    Then the system should display an email or password error message


  Scenario: Login with empty email field
    Given the user is on the login page
    When the user enters an empty email
    And enters a valid password
    And clicks the login button
    Then the system should display an email required error message


  Scenario: Login with empty password field
    Given the user is on the login page
    When the user enters the registered email
    And enters an empty password
    And clicks the login button
    Then the system should display a password required error message


  Scenario: Login with both fields empty
    Given the user is on the login page
    When the user leaves email and password empty
    And clicks the login button
    Then the system should display required field error messages


  Scenario: Login with invalid email format
    Given the user is on the login page
    When the user enters an invalid email format
    And enters a valid password
    And clicks the login button
    Then the system should display an invalid email error message


  Scenario: Login with unregistered email
    Given the user is on the login page
    When the user submits an unregistered email with valid password
    And clicks the login button
    Then the system should display an email or password error message


  Scenario: Login with incorrect password
    Given a registered user exists
    And the user is on the login page
    When the user enters the registered email
    And an incorrect password
    And clicks the login button
    Then the system should display an email or password error message


  Scenario: Login with password shorter than minimum length
    Given a registered user exists
    And the user is on the login page
    When the user enters a valid email
    And enters a password shorter than allowed
    And clicks the login button
    Then the system should display a password validation error message


  Scenario: Login after page refresh
    Given a registered user exists
    And the user is on the login page
    When the user refreshes the login page
    Then the login fields should remain available