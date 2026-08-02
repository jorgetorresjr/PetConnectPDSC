package com.PetConnect.steps;

import com.PetConnect.pages.EditPetProfilePage;
import io.cucumber.java.en.*;
import org.junit.jupiter.api.Assertions;

public class EditPetProfileSteps {

    private final EditPetProfilePage editPetProfilePage =
            new EditPetProfilePage();


    @When("the user opens the pet edit page")
    public void theUserOpensThePetEditPage() {

        editPetProfilePage.clickBackButton();
        editPetProfilePage.openFirstPetProfile();
        editPetProfilePage.clickEditButton();
    }


    @And("updates the pet information with valid data")
    public void updatesThePetInformationWithValidData() {

        editPetProfilePage.fillPetName("Rex");
        editPetProfilePage.selectSize("Grande");
        editPetProfilePage.fillAge("5");
    }


    @And("submits the changes")
    public void submitsTheChanges() {

        editPetProfilePage.clickSaveButton();
    }


    @Then("the system should display a pet update success message")
    public void theSystemShouldDisplayAPetUpdateSuccessMessage() {

        editPetProfilePage.validateSuccessMessage();
    }


    @And("changes only the pet name")
    public void changesOnlyThePetName() {

        editPetProfilePage.fillPetName("Bolt");
    }


    @And("submits the form without changing data")
    public void submitsTheFormWithoutChangingData() {

        editPetProfilePage.clickSaveButton();
    }


    @And("enters a pet name longer than {int} characters")
    public void entersAPetNameLongerThanCharacters(int length) {

        String longName = "A".repeat(length + 1);

        editPetProfilePage.fillPetName(longName);
    }


    @And("enters a pet name with less than {int} characters")
    public void entersAPetNameWithLessThanCharacters(int length) {

        editPetProfilePage.fillPetName("A");
        editPetProfilePage.clickSaveButton();
    }


    @Then("the system should display a name validation error message")
    public void theSystemShouldDisplayANameValidationErrorMessage() {

        Assertions.assertTrue(
                editPetProfilePage.isNameInvalid()
        );
    }


    @And("removes the pet name")
    public void removesThePetName() {

        editPetProfilePage.clearPetName();
    }


    @Then("the system should display a required name error message")
    public void theSystemShouldDisplayARequiredNameErrorMessage() {

        Assertions.assertTrue(
                editPetProfilePage.isNameInvalid()
        );
    }


    @And("enters a pet name containing numbers")
    public void entersAPetNameContainingNumbers() {

        editPetProfilePage.fillPetName("Rex123");
    }


    @Then("the system should display a name format error message")
    public void theSystemShouldDisplayANameFormatErrorMessage() {

        Assertions.assertTrue(
                editPetProfilePage.isNameInvalid()
        );
    }


    @And("removes the pet species")
    public void removesThePetSpecies() {

        editPetProfilePage.removeSpecies();
    }


    @Then("the system should display a required species error message")
    public void theSystemShouldDisplayARequiredSpeciesErrorMessage() {

        Assertions.assertTrue(
                editPetProfilePage.isSpeciesInvalid()
        );
    }


    @And("removes the pet size")
    public void removesThePetSize() {

        editPetProfilePage.removeSize();
    }


    @Then("the system should display a required size error message")
    public void theSystemShouldDisplayARequiredSizeErrorMessage() {

        Assertions.assertTrue(
                editPetProfilePage.isSizeInvalid()
        );
    }


    @And("enters a negative age")
    public void entersANegativeAge() {

        editPetProfilePage.fillAge("-1");
    }


    @Then("the system should display an invalid age error message")
    public void theSystemShouldDisplayAnInvalidAgeErrorMessage() {

        Assertions.assertTrue(
                editPetProfilePage.isAgeInvalid()
        );
    }


    @And("enters an age greater than {int}")
    public void entersAnAgeGreaterThan(int age) {

        editPetProfilePage.fillAge(
                String.valueOf(age + 1)
        );
    }


    @Then("the system should display an age validation error message")
    public void theSystemShouldDisplayAnAgeValidationErrorMessage() {

        Assertions.assertTrue(
                editPetProfilePage.isAgeInvalid()
        );
    }


    @And("enters observations longer than {int} characters")
    public void entersObservationsLongerThanCharacters(int length) {

        String text = "A".repeat(length + 1);

        editPetProfilePage.fillObservations(text);
    }


    @Then("the observations field should contain only {int} characters")
    public void theObservationsFieldShouldContainOnlyCharacters(int length) {

        Assertions.assertEquals(
                length,
                editPetProfilePage.getObservations().length()
        );
    }


    @And("changes the pet information")
    public void changesThePetInformation() {

        editPetProfilePage.fillPetName("NovoNome");
    }


    @And("cancels the operation")
    public void cancelsTheOperation() {

        editPetProfilePage.clickCancelButton();
    }


    @Then("the pet information should remain unchanged")
    public void thePetInformationShouldRemainUnchanged() {
        Assertions.assertTrue(editPetProfilePage.isOnPetProfilePage());
    }
}