package com.PetConnect.pages;

import com.PetConnect.utils.DriverFactory;
import org.junit.jupiter.api.Assertions;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.UUID;

public class RegisterPage {
    private final WebDriver driver;

    private final WebDriverWait wait;

    private static final String BASE_URL = "http://127.0.0.1:5500/src/main/resources/static/html/";

    public RegisterPage() {

        this.driver = DriverFactory.getDriver();

        this.wait = new WebDriverWait(driver, Duration.ofSeconds(5));
    }

    private final By name = By.id("name");
    private final By emailInput = By.id("emailRegister");
    private final By password = By.id("passwordRegister");
    private final By cpf = By.id("cpfRegister");
    private final By birthDate = By.id("birthDateRegister");
    private final By phone = By.id("phoneRegister");

    private final By street = By.id("addressStreet");
    private final By number = By.id("addressNumber");
    private final By complement = By.id("addressComplement");
    private final By neighborhood = By.id("addressNeighborhood");
    private final By city = By.id("addressCity");
    private final By state = By.id("addressState");
    private final By cep = By.id("addressCep");
    private static String existingEmail;
    private final By loginLink = By.cssSelector("a[href='login.html']");

    private final By modal = By.id("modalMessage");
    private final By modalTitle = By.id("modalTitle");
    private final By modalText = By.id("modalText");
    private final By closeModalButton = By.id("btnCloseModal");

    private final By roleSelect = By.id("roleRegister");
    private final By registerButton = By.id("btnRegister");

    private static String registeredEmail;
    private static final String registeredPassword = "#Senha123";
    private final By errorMessage = By.id("register-errors");


    public void open() {
        driver.get(BASE_URL + "register.html");

        wait.until(
                ExpectedConditions.visibilityOfElementLocated(name)
        );
    }

    public void closeModal() {

        wait.until(
                ExpectedConditions.elementToBeClickable(closeModalButton)
        );

        driver.findElement(closeModalButton)
                .click();

        wait.until(
                ExpectedConditions.invisibilityOfElementLocated(modal)
        );
    }

    public void fillValidForm(String role) {
        registeredEmail = "user" + UUID.randomUUID() + "@email.com";

        fillFormWithEmail(registeredEmail);

        Select select = new Select(driver.findElement(roleSelect));
        select.selectByValue(role);
    }

    public void clickRegister() {

        driver.findElement(registerButton)
                .click();
    }

    public void validateSuccessModal() {

        wait.until(
                ExpectedConditions.visibilityOfElementLocated(modal)
        );

        Assertions.assertEquals(
                "Cadastro realizado!",
                driver.findElement(modalTitle).getText()
        );

        Assertions.assertEquals(
                "Sua conta foi criada com sucesso.",
                driver.findElement(modalText).getText()
        );
    }

    public void validateRedirectToLogin() {

        wait.until(
                ExpectedConditions
                        .urlContains("login.html")
        );

        Assertions.assertTrue(
                driver.getCurrentUrl()
                        .contains("login.html")
        );
    }

    public void fillFormWithEmail(String email) {
        driver.findElement(name).sendKeys("Flavio Augusto");
        driver.findElement(emailInput).sendKeys(email);
        driver.findElement(password).sendKeys(registeredPassword);
        driver.findElement(cpf).sendKeys("529.982.247-25");
        driver.findElement(birthDate).sendKeys("01-01-2000");
        driver.findElement(phone).sendKeys("81999999999");
        driver.findElement(street).sendKeys("Rua Um");
        driver.findElement(number).sendKeys("123");
        driver.findElement(complement).sendKeys("Apto 1");
        driver.findElement(neighborhood).sendKeys("Centro");
        driver.findElement(city).sendKeys("Recife");
        driver.findElement(state).sendKeys("PE");
        driver.findElement(cep).sendKeys("50000-000");
    }

    public String getRegisteredEmail() {

        return registeredEmail;
    }

    public String getRegisteredPassword() {

        return registeredPassword;
    }

    public void registerExistingUser() {
        registeredEmail = "user" + UUID.randomUUID() + "@email.com";

        existingEmail = registeredEmail;

        fillFormWithEmail(registeredEmail);

        Select select = new Select(driver.findElement(roleSelect));

        select.selectByValue("PO");

        clickRegister();

        validateSuccessModal();
    }

    public void fillFormWithExistingEmail(){
        fillFormWithEmail(existingEmail);

        Select select =
                new Select(driver.findElement(roleSelect));

        select.selectByValue("PO");
    }

    public String getRegisterErrorMessage() {
        wait.until(
                ExpectedConditions.visibilityOfElementLocated(errorMessage)
        );

        return driver.findElement(errorMessage)
                .getText();
    }

    public void fillFormWithBirthDate(String date){

        fillFormWithEmail(
                "date"+UUID.randomUUID()+"@email.com"
        );

        driver.findElement(birthDate)
                .clear();

        driver.findElement(birthDate)
                .sendKeys(date);

        Select select =
                new Select(driver.findElement(roleSelect));

        select.selectByValue("PO");
    }

    public void fillInvalidForm(String role) {
        registeredEmail = "user" + UUID.randomUUID() + "@email.com";

        fillFormWithBirthDate("01-01-1800");

        Select select = new Select(driver.findElement(roleSelect));
        select.selectByValue(role);
    }

    public void fillInvalidEmailForm() {

        fillFormWithEmail("emailinvalido@");

        Select select = new Select(driver.findElement(roleSelect));
        select.selectByValue("PO");
    }

    public void clearForm() {
        driver.findElement(name).clear();
        driver.findElement(emailInput).clear();
        driver.findElement(password).clear();
        driver.findElement(cpf).clear();
        driver.findElement(birthDate).clear();
        driver.findElement(phone).clear();

        driver.findElement(street).clear();
        driver.findElement(number).clear();
        driver.findElement(complement).clear();
        driver.findElement(neighborhood).clear();
        driver.findElement(city).clear();
        driver.findElement(state).clear();
        driver.findElement(cep).clear();

    }

    public void submitEmptyForm() {

        driver.findElement(registerButton)
                .click();
    }

    public void fillInvalidPasswordForm(){
        fillFormWithEmail(
                "user" + UUID.randomUUID() + "@email.com"
        );

        driver.findElement(password)
                .clear();

        driver.findElement(password)
                .sendKeys("123");

        Select select = new Select(driver.findElement(roleSelect));
        select.selectByValue("PO");
    }

    public int getPasswordLength(){
        return driver.findElement(password)
                .getAttribute("value")
                .length();
    }

    public void fillLongPassword() {
        driver.findElement(password).sendKeys("#SEnha123456789012345678901234567890");
    }

    public int getNameLength(){
        return driver.findElement(name)
                .getAttribute("value")
                .length();
    }

    public void enterLongName() {
        driver.findElement(name).sendKeys("A".repeat(150));
    }

    public void fillInvalidCPF(){
        fillFormWithEmail(
                "cpf" + UUID.randomUUID() + "@email.com"
        );

        driver.findElement(cpf)
                .clear();

        driver.findElement(cpf)
                .sendKeys("11111111111");

        Select select = new Select(driver.findElement(roleSelect));

        select.selectByValue("PO");
    }

    public void fillWithoutRole(){
        fillFormWithEmail(
                "norole" + UUID.randomUUID() + "@email.com"
        );
    }

    public void registerExistingUser(String email){

        existingEmail = email;

        fillFormWithEmail(email);

        Select select =
                new Select(driver.findElement(roleSelect));

        select.selectByValue("PO");

        clickRegister();

        validateSuccessModal();
    }

    public void clickLoginLink(){

        wait.until(
                ExpectedConditions.invisibilityOfElementLocated(modal)
        );

        wait.until(
                ExpectedConditions.elementToBeClickable(loginLink)
        );

        driver.findElement(loginLink)
                .click();
    }

    public void fillPhone(String value) {

        driver.findElement(phone)
                .clear();

        driver.findElement(phone)
                .sendKeys(value);
    }


    public boolean isPhoneErrorDisplayed() {
        String validation =
                driver.findElement(phone)
                        .getAttribute("validationMessage");

        System.out.println("VALIDATION MESSAGE PHONE: " + validation);

        return !validation.isEmpty();
    }

    public void fillCep(String value) {

        driver.findElement(cep)
                .clear();

        driver.findElement(cep)
                .sendKeys(value);
    }


    public boolean isCepErrorDisplayed() {

        return driver.findElement(cep)
                .getAttribute("validationMessage")
                .isEmpty() == false;
    }

    public void fillState(String value) {

        driver.findElement(state)
                .clear();

        driver.findElement(state)
                .sendKeys(value);
    }


    public String getStateValue(){

        return driver.findElement(state)
                .getAttribute("value");
    }

    public void fillAddressNumber(String value){

        driver.findElement(number)
                .clear();

        driver.findElement(number)
                .sendKeys(value);
    }


    public int getAddressNumberLength(){

        return driver.findElement(number)
                .getAttribute("value")
                .length();
    }

    public void clearAddressFields() {

        driver.findElement(street).clear();
        driver.findElement(number).clear();
        driver.findElement(complement).clear();
        driver.findElement(neighborhood).clear();
        driver.findElement(city).clear();
        driver.findElement(state).clear();
        driver.findElement(cep).clear();
    }
}