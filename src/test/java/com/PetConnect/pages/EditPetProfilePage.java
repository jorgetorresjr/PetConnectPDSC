package com.PetConnect.pages;

import com.PetConnect.utils.DriverFactory;
import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.Select;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class EditPetProfilePage {

    private final WebDriver driver = DriverFactory.getDriver();

    private final WebDriverWait wait =
            new WebDriverWait(driver, Duration.ofSeconds(10));


    private final By nameField = By.id("nome");
    private final By speciesField = By.id("especie");
    private final By sizeField = By.id("raca");
    private final By ageField = By.id("idade");
    private final By observationsField = By.id("observacoes");


    private final By profileName = By.id("petName");

    private final By cancelButton = By.cssSelector("button.btn-back");
    private final By editButton = By.id("editarPetBtn");

    private final By saveButton = By.cssSelector("button[type='submit']");
    private final By backButton = By.xpath("//button[contains(text(),'Voltar')]");
    private final By viewProfileButton = By.xpath("//button[contains(text(),'Ver perfil')]");
    private final By successMessage = By.id("pet-create-errors");


    public void openFirstPetProfile() {

        wait.until(
                ExpectedConditions.elementToBeClickable(viewProfileButton)
        ).click();
    }


    public void clickEditButton() {

        wait.until(
                ExpectedConditions.elementToBeClickable(editButton)
        ).click();

        wait.until(
                ExpectedConditions.visibilityOfElementLocated(nameField)
        );
    }


    public void fillPetName(String name) {

        WebElement field =
                wait.until(
                        ExpectedConditions.visibilityOfElementLocated(nameField)
                );

        field.clear();
        field.sendKeys(name);
    }


    public void clearPetName() {

        driver.findElement(nameField).clear();
    }


    public int getPetNameLength() {

        return driver.findElement(nameField)
                .getAttribute("value")
                .length();
    }


    public void selectSize(String size) {

        WebElement field =
                wait.until(
                        ExpectedConditions.elementToBeClickable(sizeField)
                );

        Select select = new Select(field);

        select.selectByVisibleText(size);
    }


    public void removeSize() {
        Select select = new Select(driver.findElement(sizeField));

        select.selectByValue("");
    }


    public void removeSpecies() {
        Select select = new Select(driver.findElement(speciesField));

        select.selectByValue("");
    }


    public void fillAge(String age) {

        WebElement field =
                driver.findElement(ageField);

        field.clear();
        field.sendKeys(age);
    }


    public void fillObservations(String text) {

        WebElement field =
                driver.findElement(observationsField);

        field.clear();
        field.sendKeys(text);
    }


    public String getObservations() {

        return driver.findElement(observationsField)
                .getAttribute("value");
    }


    public void clickSaveButton() {

        wait.until(
                ExpectedConditions.elementToBeClickable(saveButton)
        ).click();
    }


    public void clickCancelButton() {

        wait.until(
                ExpectedConditions.elementToBeClickable(cancelButton)
        ).click();
    }


    public String getPetName() {

        return driver.findElement(profileName)
                .getText();
    }


    public boolean isFieldInvalid(By field) {

        WebElement element =
                driver.findElement(field);

        return !(Boolean)
                ((org.openqa.selenium.JavascriptExecutor) driver)
                        .executeScript(
                                "return arguments[0].checkValidity();",
                                element
                        );
    }


    public boolean isNameInvalid() {

        return isFieldInvalid(nameField);
    }


    public boolean isSpeciesInvalid() {

        return isFieldInvalid(speciesField);
    }


    public boolean isSizeInvalid() {

        return isFieldInvalid(sizeField);
    }


    public boolean isAgeInvalid() {

        return isFieldInvalid(ageField);
    }


    public Alert waitForAlert() {

        return wait.until(
                ExpectedConditions.alertIsPresent()
        );
    }


    public String getAlertText() {

        return waitForAlert().getText();
    }


    public void acceptAlert() {

        waitForAlert().accept();
    }


    public boolean isOnPetOwnerHome() {

        wait.until(
                ExpectedConditions.urlContains("petOwnerHome")
        );

        return driver.getCurrentUrl()
                .contains("petOwnerHome");
    }


    public void clickBackButton() {

        wait.until(
                ExpectedConditions.elementToBeClickable(backButton)
        ).click();
    }


    public void validateSuccessMessage() {

        String message = getSuccessMessage();

        assertEquals(
                "Pet atualizado com sucesso!",
                message
        );
    }


    public String getSuccessMessage() {

        wait.until(
                ExpectedConditions.visibilityOfElementLocated(successMessage)
        );

        return driver.findElement(successMessage)
                .getText();
    }

    public boolean isOnPetProfilePage() {
        wait.until(ExpectedConditions.urlContains("petProfile"));
        return true;
    }
}