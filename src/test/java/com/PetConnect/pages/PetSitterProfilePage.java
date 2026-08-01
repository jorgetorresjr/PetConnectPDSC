package com.PetConnect.pages;

import com.PetConnect.utils.DriverFactory;
import org.junit.jupiter.api.Assertions;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class PetSitterProfilePage {

    private final WebDriver driver = DriverFactory.getDriver();
    private final WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));

    private final By createProfileButton = By.id("criarPerfilBtn");

    private final By specialty = By.id("specialty");
    private final By certificates = By.id("certificates");

    private final By walkService = By.cssSelector("#servicesCheckboxes input[data-id='1']");
    private final By monday = By.cssSelector("input[name='dias'][value='Segunda']");

    private final By startTime = By.id("horarioInicio");
    private final By endTime = By.id("horarioFim");

    private final By successModal = By.cssSelector("#modalMessage:not(.hidden)");

    private final By modalText = By.id("modalText");

    private final By saveButton = By.cssSelector("button[type='submit']");

    public void clickCreateProfile() {

        driver.findElement(createProfileButton).click();

        wait.until(
                ExpectedConditions.urlContains("petSitterProfileCreate.html")
        );

        wait.until(
                ExpectedConditions.presenceOfElementLocated(
                        By.id("servicesCheckboxes")
                )
        );

        wait.until(
                driver -> !driver.findElement(
                        By.id("servicesCheckboxes")
                ).getText().contains("Carregando serviços")
        );
    }

    public void fillProfile() {

        driver.findElement(By.id("specialty"))
                .sendKeys("Especialista em cães");

        driver.findElement(By.id("certificates"))
                .sendKeys("Curso de Primeiros Socorros");

        wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.cssSelector("#servicesCheckboxes input[type='checkbox']")
                )
        ).click();

        wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.id("preco_1")
                )
        );

        driver.findElement(
                By.cssSelector("#servicePrices input[type='number']")
        ).sendKeys("40");

        driver.findElement(
                By.cssSelector("input[name='dias'][value='Segunda']")
        ).click();

        driver.findElement(By.id("horarioInicio"))
                .sendKeys("08:00");

        driver.findElement(By.id("horarioFim"))
                .sendKeys("18:00");
    }

    public void submitProfile() {
        driver.findElement(
                By.cssSelector("button[type='submit']")
        ).click();
    }

    public void validateSuccessModal() {

        wait.until(
                ExpectedConditions.visibilityOfElementLocated(successModal)
        );

        String message = driver.findElement(modalText).getText();

        Assertions.assertEquals(
                "Dados salvos com sucesso.",
                message
        );
    }
}
