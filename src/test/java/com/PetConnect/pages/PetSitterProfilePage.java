package com.PetConnect.pages;

import com.PetConnect.utils.DriverFactory;
import org.junit.jupiter.api.Assertions;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class PetSitterProfilePage {

    private final WebDriver driver = DriverFactory.getDriver();
    private final WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));

    private final By createProfileButton = By.id("criarPerfilBtn");
    private final By specialty = By.id("specialty");
    private final By certificates = By.id("certificates");

    private final By serviceCheckbox = By.cssSelector("#servicesCheckboxes input[type='checkbox']");
    private final By selectedService = By.cssSelector("#servicesCheckboxes input[type='checkbox']:checked");
    private final By servicePrice = By.cssSelector("#servicePrices input[type='number']");
    private final By monday = By.cssSelector("input[name='dias'][value='Segunda']");
    private final By startTime = By.id("horarioInicio");
    private final By endTime = By.id("horarioFim");

    private final By saveButton = By.cssSelector("button[type='submit']");
    private final By modal = By.cssSelector("#modalMessage:not(.hidden)");
    private final By modalText = By.id("modalText");

    private final By profileButton = By.id("criarPerfilBtn");

    public void openExistingProfile() {
        wait.until(
                ExpectedConditions.elementToBeClickable(profileButton)
        ).click();

        waitProfilePageLoaded();
    }

    public void clickCreateProfile() {

        wait.until(
                ExpectedConditions.elementToBeClickable(createProfileButton)
        ).click();

        wait.until(
                ExpectedConditions.urlContains(
                        "petSitterProfileCreate.html"
                )
        );

        wait.until(
                ExpectedConditions.presenceOfElementLocated(
                        By.id("servicesCheckboxes")
                )
        );

        wait.until(
                driver ->
                        !driver.findElement(
                                        By.id("servicesCheckboxes")
                                )
                                .getText()
                                .contains("Carregando serviços")
        );
    }


    public void fillProfile() {
        wait.until(
                ExpectedConditions.visibilityOfElementLocated(specialty)
        );


        driver.findElement(specialty)
                .sendKeys("Especialista em cães");

        driver.findElement(certificates)
                .sendKeys("Curso de Primeiros Socorros");
        selectService();

        enterServicePrice(
                getMinimumServicePrice()
        );

        driver.findElement(monday)
                .click();

        driver.findElement(startTime)
                .sendKeys("08:00");

        driver.findElement(endTime)
                .sendKeys("18:00");
    }

    public void fillProfileWithoutServices() {
        removeAllServices();

        driver.findElement(specialty)
                .sendKeys("Especialista em cães");

        driver.findElement(certificates)
                .sendKeys("Curso de Primeiros Socorros");

        driver.findElement(monday)
                .click();

        driver.findElement(startTime)
                .sendKeys("08:00");

        driver.findElement(endTime)
                .sendKeys("18:00");
    }

    public void removeAllServices() {
        List<WebElement> services =
                driver.findElements(
                        By.cssSelector(
                                "#servicesCheckboxes input[type='checkbox']:checked"
                        )
                );
        for(WebElement service : services) {
            service.click();
        }
    }

    public void selectService() {
        WebElement checkbox =
                wait.until(
                        ExpectedConditions.elementToBeClickable(
                                serviceCheckbox
                        )
                );

        if(!checkbox.isSelected()) {
            checkbox.click();

        }
    }

    public void enterServicePrice(String price) {
        WebElement field =
                wait.until(
                        ExpectedConditions.visibilityOfElementLocated(
                                servicePrice
                        )
                );
        field.clear();
        field.sendKeys(price);
        field.sendKeys(
                org.openqa.selenium.Keys.TAB
        );
    }


    public String getServicePrice() {

        return wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        servicePrice
                )
        ).getAttribute("value");
    }

    public boolean isServicePriceFilled() {
        return !getServicePrice().isEmpty();

    }

    public String getMinimumServicePrice() {

        return wait.until(
                ExpectedConditions.presenceOfElementLocated(
                        selectedService
                )
        ).getAttribute(
                "data-base-price"
        );
    }

    public void submitProfile() {

        wait.until(
                ExpectedConditions.elementToBeClickable(
                        saveButton
                )
        ).click();

    }

    public void validateProfileUpdateSuccess() {
        wait.until(ExpectedConditions.urlContains(
                "petSitterHome"
        ));

        Assertions.assertTrue(
                driver.getCurrentUrl().contains("petSitterHome"),
                "Usuário não foi redirecionado após atualizar perfil"
        );
    }

    public String getModalMessage() {
        return wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        modalText
                )
        ).getText();

    }

    public void waitModal() {
        wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        modal
                )
        );

    }

    public boolean isProfileLoaded() {
        wait.until(
                ExpectedConditions.visibilityOfElementLocated(specialty)
        );

        return !driver.findElement(specialty)
                .getAttribute("value")
                .isBlank();
    }

    public void changeSpecialty(String value) {
        WebElement field =
                wait.until(
                        ExpectedConditions.visibilityOfElementLocated(
                                specialty
                        )
                );

        field.clear();

        field.sendKeys(value);

    }

    public void waitProfilePageLoaded() {
        wait.until(
                ExpectedConditions.or(
                        ExpectedConditions.urlContains(
                                "petSitterProfileCreate.html"
                        ),

                        ExpectedConditions.urlContains(
                                "petSitterProfileEdit.html"
                        )
                )
        );
    }
}