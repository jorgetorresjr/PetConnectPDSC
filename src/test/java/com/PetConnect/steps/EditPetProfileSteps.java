package com.PetConnect.steps;

import com.PetConnect.pages.EditPetProfilePage;
import io.cucumber.java.en.*;
import org.junit.jupiter.api.Assertions;

public class EditPetProfileSteps {

    private final EditPetProfilePage editPetProfilePage = new EditPetProfilePage();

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
}