package com.PetConnect.pages;

import com.PetConnect.utils.DriverFactory;
import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class PetPage {

    private final WebDriver driver = DriverFactory.getDriver();
    private final WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));

    private static final String BASE_URL = "http://127.0.0.1:5500/src/main/resources/static/html/";

    private final By newPetButton = By.id("cadastrarPetBtn");

    private final By nameField = By.id("nome");
    private final By specieField = By.id("especie");
    private final By breedField = By.id("raca");
    private final By ageField = By.id("idade");
    private final By observationsField = By.id("observacoes");

    private final By successMessage = By.id("pet-create-errors");
    private final By saveButton = By.cssSelector("button[type='submit']");
    private final By viewProfileButton = By.xpath("//button[contains(text(),'Ver Perfil')]");


    public void open() {
        driver.get(BASE_URL + "petCreate.html");
    }

    public void clickNewPetButton() {
        driver.findElement(newPetButton).click();
    }

    public void fillPetForm(String name,
                            String specie,
                            String breed,
                            String age,
                            String observations) {

        driver.findElement(nameField).sendKeys(name);
        driver.findElement(specieField).sendKeys(specie);
        Select sizeField = new Select(driver.findElement(breedField));
        sizeField.selectByVisibleText(breed);
        driver.findElement(ageField).sendKeys(age);
        driver.findElement(observationsField).sendKeys(observations);
    }

    public void openFirstPetProfile() {
        wait.until(ExpectedConditions.urlContains("petOwnerHome.html"));

        wait.until(ExpectedConditions.elementToBeClickable(viewProfileButton))
                .click();
    }

    public void submitPetRegistration() {
        driver.findElement(saveButton).click();
    }

    public boolean isPetPageLoaded() {

        wait.until(
                ExpectedConditions.urlContains("petCreate.html")
        );

        return driver.getCurrentUrl().contains("petCreate.html");
    }

    public boolean isHomePageLoaded() {

        wait.until(
                ExpectedConditions.urlContains("petOwnerHome.html")
        );

        return driver.getCurrentUrl().contains("petOwnerHome.html");
    }

    public void validateSuccessMessage() {

        String message = getRegisterSuccessMessage();

        assertEquals(
                "Pet cadastrado com sucesso!",
                message
        );
    }

    public void fillPetFormWithLongName() {
        String longName = "K".repeat(300);
        fillPetForm(
                longName,
                "Gato",
                "Pequeno",
                "2",
                "Teste"
        );
    }

    public void verifyNameLength() {
        String value = driver.findElement(nameField).getAttribute("value");

        assertEquals(90, value.length());
    }

    public String getRegisterSuccessMessage() {

        wait.until(
                ExpectedConditions.visibilityOfElementLocated(successMessage)
        );

        return driver.findElement(successMessage)
                .getText();
    }

    public void fillPetFormWithoutName() {
        fillPetForm("", "Cachorro", "Médio", "5", "Teste");
    }

    public void fillPetFormWithoutSpecies() {
        driver.findElement(nameField).sendKeys("Rex");

        Select size = new Select(driver.findElement(breedField));
        size.selectByVisibleText("Médio");

        driver.findElement(ageField).sendKeys("5");
        driver.findElement(observationsField).sendKeys("Teste");
    }

    public void fillPetFormWithoutSize() {
        driver.findElement(nameField).sendKeys("Rex");

        Select species = new Select(driver.findElement(specieField));
        species.selectByVisibleText("Cachorro");

        driver.findElement(ageField).sendKeys("5");
        driver.findElement(observationsField).sendKeys("Teste");
    }

    public void fillPetFormWithoutAge() {
        driver.findElement(nameField).sendKeys("Rex");

        Select species = new Select(driver.findElement(specieField));
        species.selectByVisibleText("Cachorro");

        Select size = new Select(driver.findElement(breedField));
        size.selectByVisibleText("Médio");

        driver.findElement(observationsField).sendKeys("Teste");
    }

    public void fillPetFormWithInvalidAge() {

        fillPetForm(
                "Rex",
                "Cachorro",
                "Médio",
                "999",
                "Teste"
        );
    }

    public void fillObservationsLongerThan(int max) {

        fillPetForm(
                "Rex",
                "Cachorro",
                "Médio",
                "5",
                "A".repeat(max + 1)
        );
    }

    public void validateObservationsLength() {

        String value =
                driver.findElement(observationsField)
                        .getAttribute("value");

        assertEquals(500, value.length());
    }

    public void validateBrowserValidationMessage(String id, String expected) {

        String message = driver.findElement(By.id(id))
                .getAttribute("validationMessage");

        assertEquals(expected, message);
    }

    public void validateInvalidAge() {
        String message = driver.findElement(ageField)
                .getAttribute("validationMessage");

        assertEquals(
                "O valor deve ser menor ou igual a 50.",
                message
        );
    }

    public boolean isAgeErrorDisplayed() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));

        WebElement errorMessage = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.id("pet-create-errors")
                )
        );

        return errorMessage.getText().contains("Idade");
    }

    public boolean isOnPetRegistrationPage() {
        return driver.getCurrentUrl().contains("petCreate");
    }
}