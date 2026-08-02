package com.PetConnect.steps;

import com.PetConnect.pages.LoginPage;

import com.PetConnect.pages.RegisterPage;
import io.cucumber.java.en.*;

import org.junit.jupiter.api.Assertions;

public class LoginSteps {

    LoginPage loginPage = new LoginPage();
    RegisterPage registerPage = new RegisterPage();

    @Given("a registered user exists")
    public void createValidUser() {

        registerPage.open();

        registerPage.registerExistingUser();
    }

    @When("the user is on the login page")
    public void openLoginPage() {

        loginPage.open();
    }

    @When("the user submits valid login credentials")
    public void submitValidCredentials() {

        loginPage.fillCredentials(
                registerPage.getRegisteredEmail(),
                registerPage.getRegisteredPassword()
        );
    }

    @And("clicks the login button")
    public void clickLoginButton() {

        loginPage.clickLoginButton();
    }

    @Then("the user should be redirected to the home page")
    public void validateLoginSuccess() {

        Assertions.assertTrue(
                loginPage.isHomePageLoaded("petOwnerHome.html")
        );
    }

    @When("the user submits invalid login credentials")
    public void submitInvalidCredentials() {

        loginPage.fillCredentials(
                "errado@email.com",
                "senhaerrada"
        );
    }

    @Then("the system should display an email or password error message")
    public void validateErrorMessage() {

        Assertions.assertEquals(
                "Email ou senha incorretos",
                loginPage.getLoginErrorMessage()
        );
    }

    @When("the user enters an empty email")
    public void theUserEntersAnEmptyEmail() {
        loginPage.fillEmail("");
    }

    @And("enters a valid password")
    public void entersAValidPassword() {
        loginPage.fillPassword(
                registerPage.getRegisteredPassword()
        );
    }

    @Then("the system should display an email required error message")
    public void theSystemShouldDisplayAnEmailRequiredErrorMessage() {

        Assertions.assertEquals(
                "Preencha e-mail e senha.",
                loginPage.getLoginErrorMessage()
        );
    }


    @And("enters an empty password")
    public void entersAnEmptyPassword() {
        loginPage.fillPassword("");
    }

    @Then("the system should display a password required error message")
    public void theSystemShouldDisplayAPasswordRequiredErrorMessage() {
        Assertions.assertEquals(
                "Preencha e-mail e senha.",
                loginPage.getLoginErrorMessage()
        );
    }

    @When("the user leaves email and password empty")
    public void theUserLeavesEmailAndPasswordEmpty() {
        loginPage.fillCredentials("", "");
    }

    @Then("the system should display required field error messages")
    public void theSystemShouldDisplayRequiredFieldErrorMessages() {
        Assertions.assertEquals(
                "Preencha e-mail e senha.",
                loginPage.getLoginErrorMessage()
        );
    }

    @When("the user enters an invalid email format")
    public void theUserEntersAnInvalidEmailFormat() {
        loginPage.fillEmail(
                "emailinvalido"
        );
    }

    @Then("the system should display an invalid email error message")
    public void theSystemShouldDisplayAnInvalidEmailErrorMessage() {
        Assertions.assertTrue(
                loginPage.getLoginErrorMessage()
                        .contains("deve ser um endereço de e-mail bem formado")
        );
    }

    @When("the user submits an unregistered email with valid password")
    public void theUserSubmitsAnUnregisteredEmailWithValidPassword() {
        loginPage.fillCredentials(
                "naocadastrado@email.com",
                "Senha@123"
        );
    }

    @When("the user enters the registered email")
    public void theUserEntersTheRegisteredEmail() {
        loginPage.fillEmail(
                registerPage.getRegisteredEmail()
        );
    }

    @And("an incorrect password")
    public void anIncorrectPassword() {
        loginPage.fillPassword(
                "SenhaErrada123"
        );
    }
    @When("the user enters a valid email")
    public void theUserEntersAValidEmail() {

        loginPage.fillEmail(
                registerPage.getRegisteredEmail()
        );
    }

    @And("enters a password shorter than allowed")
    public void entersAPasswordShorterThanAllowed() {
        loginPage.fillPassword(
                "123"
        );
    }

    @Then("the system should display a password validation error message")
    public void theSystemShouldDisplayAPasswordValidationErrorMessage() {
        Assertions.assertTrue(
                loginPage.getLoginErrorMessage()
                        .contains("senha")
        );
    }

    @When("the user refreshes the login page")
    public void theUserRefreshesTheLoginPage() {
        loginPage.refreshPage();
    }

    @Then("the login fields should remain available")
    public void theLoginFieldsShouldRemainAvailable() {
        Assertions.assertTrue(
                loginPage.isEmailFieldDisplayed()
        );

        Assertions.assertTrue(
                loginPage.isPasswordFieldDisplayed()
        );
    }
}