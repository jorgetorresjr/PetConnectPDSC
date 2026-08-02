Feature: Pet sitter profile


  Scenario: Complete the pet sitter profile successfully
    Given the user is registered as a pet sitter
    When the pet sitter logs in with the registered credentials
    And the user opens the profile creation page
    And fills the pet sitter profile with valid data
    And submits the profile
    Then the system should display a profile creation success message


  Scenario: Create pet sitter profile without additional services
    Given the user is registered as a pet sitter
    And the pet sitter logs in with the registered credentials
    And the user opens the profile creation page
    When the user fills the profile without selecting services
    And submits the profile
    Then the profile should be saved successfully


  Scenario: Add a service with valid price
    Given the user is registered as a pet sitter
    And the pet sitter logs in with the registered credentials
    And the user opens the profile creation page
    When the user selects a service
    And enters a price greater than or equal to the minimum price
    Then the service price should be accepted


  Scenario: Add a service with price below the minimum value
    Given the user is registered as a pet sitter
    And the pet sitter logs in with the registered credentials
    And the user opens the profile creation page
    When the user selects a service
    And enters a price below the minimum allowed value
    Then the system should display a minimum price validation message
    And the price should be reset to the minimum value

  Scenario: Load existing pet sitter profile successfully
    Given the pet sitter already has a registered profile
    When the user opens the profile creation page
    Then the system should load the existing profile data


  Scenario: Update pet sitter profile successfully
    Given the pet sitter already has a registered profile
    When the user changes profile information
    And submits the profile
    Then the system should display a profile update success message