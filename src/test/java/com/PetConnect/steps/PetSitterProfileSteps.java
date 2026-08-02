package com.PetConnect.steps;

import com.PetConnect.pages.LoginPage;
import com.PetConnect.pages.PetSitterProfilePage;
import com.PetConnect.pages.RegisterPage;
import io.cucumber.java.en.*;
import org.junit.jupiter.api.Assertions;

public class PetSitterProfileSteps {

    private final RegisterPage registerPage = new RegisterPage();
    private final LoginPage loginPage = new LoginPage();
    private final PetSitterProfilePage petSitterProfilePage = new PetSitterProfilePage();


    @Given("the user is registered as a pet sitter")
    public void userIsRegisteredAsPetSitter() {

        registerPage.open();

        registerPage.fillValidForm("PS");

        registerPage.clickRegister();

        registerPage.validateSuccessModal();
        registerPage.validateRedirectToLogin();
    }


    @And("the pet sitter logs in with the registered credentials")
    public void loginPetSitter() {

        loginPage.fillCredentials(
                registerPage.getRegisteredEmail(),
                registerPage.getRegisteredPassword()
        );

        loginPage.clickLoginButton();

        Assertions.assertTrue(
                loginPage.isHomePageLoaded("petSitterHome.html")
        );
    }


    @And("the user opens the profile creation page")
    public void openProfileCreationPage() {

        petSitterProfilePage.clickCreateProfile();

    }


    @And("fills the pet sitter profile with valid data")
    public void fillProfile() {

        petSitterProfilePage.fillProfile();

    }


    @And("submits the profile")
    public void submitProfile() {

        petSitterProfilePage.submitProfile();

    }


    @Then("the system should display a profile creation success message")
    public void validateSuccessMessage() {
        Assertions.assertTrue(
                loginPage.isHomePageLoaded("petSitterHome.html")
        );
    }


    @When("the user selects a service")
    public void selectService() {

        petSitterProfilePage.selectService();

    }


    @And("enters a price greater than or equal to the minimum price")
    public void entersValidPrice() {

        String minimumPrice =
                petSitterProfilePage.getMinimumServicePrice();

        petSitterProfilePage.enterServicePrice(minimumPrice);

    }


    @Then("the service price should be accepted")
    public void servicePriceAccepted() {

        Assertions.assertTrue(
                petSitterProfilePage.isServicePriceFilled()
        );

    }


    @And("enters a price below the minimum allowed value")
    public void entersInvalidPrice() {

        String minimum =
                petSitterProfilePage.getMinimumServicePrice();

        double invalidPrice =
                Double.parseDouble(minimum) - 1;

        petSitterProfilePage.enterServicePrice(
                String.valueOf(invalidPrice)
        );
    }


    @Then("the system should display a minimum price validation message")
    public void minimumPriceValidation() {

        petSitterProfilePage.waitModal();

        Assertions.assertTrue(
                petSitterProfilePage
                        .getModalMessage()
                        .contains("O valor mínimo")
        );
    }


    @Then("the price should be reset to the minimum value")
    public void priceShouldBeReset() {

        Assertions.assertEquals(
                petSitterProfilePage.getMinimumServicePrice(),
                petSitterProfilePage.getServicePrice()
        );

    }




    @Then("the price should be automatically adjusted to {double}")
    public void priceShouldBeAdjusted(double value) {

        Assertions.assertEquals(
                String.valueOf(value),
                petSitterProfilePage.getServicePrice()
        );

    }


    @Given("the pet sitter already has a registered profile")
    public void existingProfile() {
        registerPage.open();

        registerPage.fillValidForm("PS");
        registerPage.clickRegister();

        registerPage.validateSuccessModal();
        registerPage.closeModal();

        loginPage.loginExistingPetSitter(
                registerPage.getRegisteredEmail(),
                registerPage.getRegisteredPassword()
        );

        Assertions.assertTrue(
                loginPage.isHomePageLoaded("petSitterHome.html")
        );

        petSitterProfilePage.clickCreateProfile();

        petSitterProfilePage.fillProfile();

        petSitterProfilePage.submitProfile();

        Assertions.assertTrue(
                loginPage.isHomePageLoaded("petSitterHome.html")
        );
    }

    @When("the user changes profile information")
    public void changeProfileInformation() {

        petSitterProfilePage.openExistingProfile();

        petSitterProfilePage.changeSpecialty(
                "Especialista em gatos"
        );
    }


    @Then("the system should display a profile update success message")
    public void updateSuccessMessage() {

        petSitterProfilePage.validateProfileUpdateSuccess();

    }


    @Then("the system should load the existing profile data")
    public void loadExistingProfile() {
        Assertions.assertTrue(
                petSitterProfilePage.isProfileLoaded()
        );
    }


    @When("the user fills the profile without selecting services")
    public void fillProfileWithoutServices() {

        petSitterProfilePage.fillProfileWithoutServices();

    }


    @Then("the profile should be saved successfully")
    public void profileShouldBeSavedSuccessfully() {

        Assertions.assertTrue(
                loginPage.isHomePageLoaded("petSitterHome.html")
        );

    }
}