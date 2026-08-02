package com.PetConnect.steps;

import com.PetConnect.pages.RegisterPage;
import io.cucumber.java.en.*;
import org.junit.jupiter.api.Assertions;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class RegisterSteps {

    RegisterPage registerPage = new RegisterPage();

    @Given("the user is on the registration page")
    public void openRegisterPage() {

        registerPage.open();
    }

    @When("the user submits valid registration data")
    public void submitValidData() {

        registerPage.fillValidForm("PO");
    }

    @And("clicks the register button")
    public void clickRegisterButton() {

        registerPage.clickRegister();
    }

    @Then("the account should be created successfully")
    public void validateRegisterSuccess() {

        registerPage.validateSuccessModal();
    }

    @Then("the user should be redirected to the login page")
    public void validateRedirect() {

        registerPage.validateRedirectToLogin();
    }


    @When("the user submits registration data with an existing email")
    public void submitExistingEmail() {
        registerPage.open();

        registerPage.fillFormWithExistingEmail();
    }

    @Then("the system should display an email already registered error")
    public void validateDuplicateEmailError() {
        Assertions.assertEquals(
                "Email já registrado",
                registerPage.getRegisterErrorMessage()
        );
    }

    @When("the user enters an invalid date of birth")
    public void theUserEntersAnInvalidDateOfBirth() {
        registerPage.fillInvalidForm("PO");
    }

    @Then("the system should display a date of birth validation error")
    public void theSystemShouldDisplayADateOfBirthValidationError() {
        Assertions.assertEquals(
                "• Data de nascimento: O usuário deve ter entre 18 e 110 anos.",
                registerPage.getRegisterErrorMessage()
        );

    }

    @When("the user enters an invalid email address")
    public void enterInvalidEmail() {

        registerPage.fillInvalidEmailForm();
    }


    @Then("the system should display an email validation error")
    public void validateInvalidEmail() {

        Assertions.assertTrue(
                registerPage.getRegisterErrorMessage()
                        .contains("E-mail")
        );
    }

    @When("the user submits the registration form with empty required fields")
    public void submitEmptyFields() {
        registerPage.submitEmptyForm();
    }


    @Then("the system should display required field validation errors")
    public void validateRequiredErrors() {
        Assertions.assertTrue(
                registerPage.getRegisterErrorMessage()
                        .contains("obrigatório")
        );
    }

    @When("the user enters a password that does not meet security requirements")
    public void invalidPassword(){

        registerPage.fillInvalidPasswordForm();
    }


    @Then("the system should display a password validation error")
    public void passwordError(){
        Assertions.assertTrue(
                registerPage.getRegisterErrorMessage()
                        .contains("Senha")
        );
    }

    @When("the user enters a password longer than 20 characters")
    public void enterLongPassword(){

        registerPage.fillLongPassword();
    }


    @Then("the password field should contain only 20 characters")
    public void validatePasswordLength(){

        Assertions.assertEquals(
                20,
                registerPage.getPasswordLength()
        );
    }

    @When("the user enters a name longer than 100 characters")
    public void enterLongName(){

        registerPage.enterLongName();
    }


    @Then("the name field should contain only 100 characters")
    public void validateNameLength(){

        Assertions.assertEquals(
                100,
                registerPage.getNameLength()
        );
    }

    @When("the user enters an invalid CPF")
    public void invalidCpf(){
        registerPage.fillInvalidCPF();
    }


    @Then("the system should display a CPF validation error")
    public void cpfError(){
        Assertions.assertTrue(
                registerPage.getRegisterErrorMessage()
                        .contains("CPF")
        );
    }

    @When("the user does not select a profile type")
    public void withoutRole(){

        registerPage.fillWithoutRole();
    }

    @When("the user enters a future birth date")
    public void futureBirthDate(){

        registerPage.fillFormWithBirthDate("2103-12-01");
    }

    @When("the user enters a birth date indicating an age below the minimum allowed")
    public void underage(){
        registerPage.fillFormWithBirthDate("2020-01-01");
    }

    @When("the user clicks \"Já possuo uma conta\"")
    public void clickLogin(){

        registerPage.clickLoginLink();
    }

    @When("the user enters an invalid phone number")
    public void theUserEntersAnInvalidPhoneNumber(){

        registerPage.fillFormWithEmail(
                "phone" + UUID.randomUUID() + "@email.com"
        );

        registerPage.fillPhone("123");
    }

    @Then("the system should display a phone validation error")
    public void theSystemShouldDisplayAPhoneValidationError() {

        String error = registerPage.getRegisterErrorMessage();

        Assertions.assertEquals(
                "• Telefone: O telefone deve ter entre 10 e 15 caracteres.",
                error
        );
    }

    @When("the user enters an invalid CEP")
    public void theUserEntersAnInvalidCep() {
        registerPage.fillCep("000");
    }

    @Then("the system should display a CEP validation error")
    public void theSystemShouldDisplayACepValidationError() {

        String error = registerPage.getRegisterErrorMessage();

        System.out.println("ERRO CEP: " + error);

        Assertions.assertTrue(
                error.contains("CEP")
        );
    }

    @When("the user enters a state code longer than {int} characters")
    public void theUserEntersStateCodeLongerThanCharacters(Integer size) {

        String state = "A".repeat(size);

        registerPage.fillState(state);
    }


    @Then("the state field should contain only {int} characters")
    public void theStateFieldShouldContainOnlyCharacters(Integer maxSize) {

        assertEquals(
                maxSize,
                registerPage.getStateValue().length()
        );
    }

    @When("the user enters an address number longer than {int} digits")
    public void theUserEntersAddressNumberLongerThanDigits(Integer size){

        registerPage.fillAddressNumber(
                "1".repeat(size)
        );
    }


    @Then("the address number field should contain only {int} digits")
    public void theAddressNumberFieldShouldContainOnlyDigits(Integer maxSize){

        Assertions.assertEquals(
                maxSize,
                registerPage.getAddressNumberLength()
        );
    }

    @Then("the system should display a profile selection error")
    public void profileSelectionError() {

        String error = registerPage.getRegisterErrorMessage();

        System.out.println("ERRO RECEBIDO: " + error);

        Assertions.assertEquals(
                "Invalid role.",
                error
        );
    }

    @When("the user submits registration data without completing the address")
    public void submitIncompleteAddress() {

        registerPage.fillFormWithEmail(
                "address" + UUID.randomUUID() + "@email.com"
        );

        registerPage.clearAddressFields();
    }

    @Then("the system should display address validation errors")
    public void addressValidationErrors() {

        String error = registerPage.getRegisterErrorMessage();

        System.out.println("ERRO ENDEREÇO: " + error);

        Assertions.assertTrue(
                error.contains("Logradouro: O logradouro é obrigatório.")
                        && error.contains("Cidade: A cidade é obrigatória.")
                        && error.contains("Número: O número é obrigatório.")
                        && error.contains("CEP: O CEP é obrigatório.")
                        && error.contains("Bairro: O bairro é obrigatório."),
                "Address validation errors were not displayed correctly"
        );
    }
}