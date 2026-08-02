package com.PetConnect.steps;

import com.PetConnect.pages.LoginPage;
import com.PetConnect.pages.PetPage;
import com.PetConnect.pages.RegisterPage;
import io.cucumber.java.en.*;
import org.junit.jupiter.api.Assertions;

public class PetSteps {

    private final RegisterPage registerPage = new RegisterPage();
    private final LoginPage loginPage = new LoginPage();
    private final PetPage petPage = new PetPage();

    @Given("the user is registered as a pet owner")
    public void userIsRegisteredAsPetOwner() {
        registerPage.open();
        registerPage.fillValidForm("PO");
        registerPage.clickRegister();
        registerPage.validateSuccessModal();
        registerPage.validateRedirectToLogin();
    }

    @And("the user is logged in")
    public void userIsLoggedIn() {
        loginPage.fillCredentials(
                registerPage.getRegisteredEmail(),
                registerPage.getRegisteredPassword()
        );

        loginPage.clickLoginButton();
        Assertions.assertTrue(loginPage.isHomePageLoaded("petOwnerHome.html"));
    }

    @And("the user has a registered pet")
    public void userHasRegisteredPet() {
        petPage.clickNewPetButton();
        petPage.fillPetForm("Rex", "Cachorro", "Médio", "5", "obs");
        petPage.submitPetRegistration();
        petPage.validateSuccessMessage();
    }

    @And("the user is on the pet profile page")
    public void userIsOnPetProfilePage() {
        petPage.open();
    }

    @When("the user registers as a pet owner with valid data")
    public void registerPetOwner() {

        registerPage.fillValidForm("PO");
        registerPage.clickRegister();
        registerPage.validateSuccessModal();
        registerPage.validateRedirectToLogin();
    }

    @And("the user logs in with the registered credentials")
    public void loginWithRegisteredCredentials() {
        loginPage.fillCredentials(
                registerPage.getRegisteredEmail(),
                registerPage.getRegisteredPassword()
        );

        loginPage.clickLoginButton();

        Assertions.assertTrue(
                loginPage.isHomePageLoaded("petOwnerHome.html")
        );
    }

    @And("the user opens the pet registration page")
    public void openPetRegistrationPage() {

        petPage.clickNewPetButton();
        petPage.isPetPageLoaded();
    }

    @And("the user fills the pet form with valid data")
    public void fillPetForm() {
        petPage.fillPetForm(
                "Rex",
                "Cachorro",
                "Médio",
                "5",
                "Nenhuma observação"
        );
    }

    @And("submits the pet registration")
    public void submitPetRegistration() {

        petPage.submitPetRegistration();
    }

    @Then("the system should display a pet registration success message")
    public void validateSuccessMessage() {

        petPage.validateSuccessMessage();
    }

    @When("the user enters a pet name longer than 90 characters")
    public void fillFormWithLongName() {
        petPage.fillPetFormWithLongName();

    }

    @Then("the name field should contain only 90 characters")
    public void validateFillFormWithLongName() {

        petPage.verifyNameLength();
    }

    @When("the user leaves the pet name empty")
    public void theUserLeavesThePetNameEmpty() {
        petPage.fillPetFormWithoutName();
    }

    @When("the user fills the form without selecting a species")
    public void theUserFillsTheFormWithoutSelectingASpecies() {
        petPage.fillPetFormWithoutSpecies();
    }

    @When("the user fills the form without selecting a size")
    public void theUserFillsTheFormWithoutSelectingASize() {
        petPage.fillPetFormWithoutSize();
    }

    @When("the user fills the form without informing the age")
    public void theUserFillsTheFormWithoutInformingTheAge() {
        petPage.fillPetFormWithoutAge();
    }

    @When("the user enters an age greater than the allowed limit")
    public void theUserEntersAnAgeGreaterThanTheAllowedLimit() {
        petPage.fillPetFormWithInvalidAge();
    }

    @Then("the system should remain on the pet registration page")
    public void theSystemShouldRemainOnThePetRegistrationPage() {
        Assertions.assertTrue(petPage.isOnPetRegistrationPage());
    }

    @When("the user enters observations longer than {int} characters")
    public void theUserEntersObservationsLongerThanCharacters(int max) {
        petPage.fillObservationsLongerThan(max);
    }

    @Then("the system should display an observations length error message")
    public void theSystemShouldDisplayAnObservationsLengthErrorMessage() {
        petPage.validateObservationsLength();
    }

    @When("the user registers a pet with valid data")
    public void theUserRegistersAPetWithValidData() {
        petPage.fillPetForm(
                "Rex",
                "Cachorro",
                "Médio",
                "5",
                "Primeiro pet"
        );
        petPage.submitPetRegistration();
        petPage.validateSuccessMessage();
    }

    @And("the user registers another pet with valid data")
    public void theUserRegistersAnotherPetWithValidData() {

        Assertions.assertTrue(petPage.isHomePageLoaded());

        petPage.clickNewPetButton();

        petPage.fillPetForm(
                "Mel",
                "Gato",
                "Pequeno",
                "2",
                "Segundo pet"
        );

        petPage.submitPetRegistration();
        petPage.validateSuccessMessage();
    }

    @Then("both pets should be successfully registered")
    public void bothPetsShouldBeSuccessfullyRegistered() {
        Assertions.assertTrue(petPage.isHomePageLoaded());
    }
}