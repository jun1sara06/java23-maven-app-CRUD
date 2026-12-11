package com.example.funcionales;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class UsuarioFuncionalIT {

    private static WebDriver driver;
    private static WebDriverWait wait;
    private static final String URL_APP = "https://mern-crud-mpfr.onrender.com/";
    private static final String NOMBRE_ORIGINAL = "Ana Prueba";
    private static final String NOMBRE_EDITADO = "Ana Prueba Editada";
    private static final String CORREO_PRUEBA = "anaprueba2026@correo.com";

    @BeforeAll
    public static void setUpClass() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless=new");
        options.addArguments("--window-size=1920,1080");

        driver = new ChromeDriver(options);
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(120));
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        wait = new WebDriverWait(driver, Duration.ofSeconds(60));

        driver.get(URL_APP);
        wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//div[@id='root']//table")));
    }

    @BeforeEach
    public void cerrarModalesAbiertos() {
        new Actions(driver).sendKeys(Keys.ESCAPE).perform();
    }

    @AfterAll
    public static void tearDownClass() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test
    @Order(1)
    public void testCrearUsuarioCaminoFeliz() {
        driver.findElement(By.xpath("//div[@id='root']/div/div[2]/button")).click();
        driver.findElement(By.name("name")).click();
        driver.findElement(By.name("name")).clear();
        driver.findElement(By.name("name")).sendKeys(NOMBRE_ORIGINAL);
        driver.findElement(By.name("email")).clear();
        driver.findElement(By.name("email")).sendKeys(CORREO_PRUEBA);
        driver.findElement(By.name("age")).clear();
        driver.findElement(By.name("age")).sendKeys("25");

        driver.findElement(By.xpath("(.//*[normalize-space(text()) and normalize-space(.)='Gender'])[2]/following::div[1]")).click();
        driver.findElement(By.xpath("(.//*[normalize-space(text()) and normalize-space(.)='Male'])[2]/following::div[1]")).click();
        driver.findElement(By.xpath("(.//*[normalize-space(text()) and normalize-space(.)='Woah!'])[1]/following::button[1]")).click();

        WebElement mensajeExito = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("(.//*[normalize-space(text()) and normalize-space(.)='Nice one!'])[1]/following::p[1]")));
        assertEquals("Successfully added!", mensajeExito.getText());
    }

    @Test
    @Order(2)
    public void testCrearUsuarioCorreoRepetido() {
        driver.findElement(By.xpath("//div[@id='root']/div/div[2]/button")).click();
        driver.findElement(By.name("name")).click();
        driver.findElement(By.name("name")).clear();
        driver.findElement(By.name("name")).sendKeys(NOMBRE_ORIGINAL);
        driver.findElement(By.name("email")).clear();
        driver.findElement(By.name("email")).sendKeys(CORREO_PRUEBA);
        driver.findElement(By.name("age")).clear();
        driver.findElement(By.name("age")).sendKeys("25");

        driver.findElement(By.xpath("(.//*[normalize-space(text()) and normalize-space(.)='Gender'])[2]/following::div[1]")).click();
        driver.findElement(By.xpath("(.//*[normalize-space(text()) and normalize-space(.)='Male'])[2]/following::div[1]")).click();
        driver.findElement(By.xpath("(.//*[normalize-space(text()) and normalize-space(.)='Woah!'])[1]/following::button[1]")).click();

        WebElement mensajeError = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("(.//*[normalize-space(text()) and normalize-space(.)='Woah!'])[1]/following::p[1]")));
        assertEquals("That email is already taken.", mensajeError.getText());
    }

    @Test
    @Order(3)
    public void testBuscarUsuarioEnTabla() {
        WebElement celdaCorreo = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//div[@id='root']/div/div[2]/table/tbody/tr/td[normalize-space(text())='" + CORREO_PRUEBA + "']")));
        assertEquals(CORREO_PRUEBA, celdaCorreo.getText());
    }

    @Test
    @Order(4)
    public void testActualizarUsuarioCaminoFeliz() {
        WebElement botonEditar = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//div[@id='root']/div/div[2]/table/tbody/tr[td[normalize-space(text())='" + CORREO_PRUEBA + "']]/td[5]/button[1]")));
        botonEditar.click();

        WebElement campoNombre = wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("name")));
        campoNombre.click();
        campoNombre.clear();
        campoNombre.sendKeys(NOMBRE_EDITADO);

        driver.findElement(By.xpath("(.//*[normalize-space(text()) and normalize-space(.)='Woah!'])[1]/following::button[1]")).click();

        WebElement mensajeExito = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("(.//*[normalize-space(text()) and normalize-space(.)='Nice one!'])[1]/following::p[1]")));
        assertEquals("Successfully updated!", mensajeExito.getText());
    }

    @Test
    @Order(5)
    public void testActualizarUsuarioCorreoInvalido() {
        WebElement botonEditar = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//div[@id='root']/div/div[2]/table/tbody/tr[td[normalize-space(text())='" + CORREO_PRUEBA + "']]/td[5]/button[1]")));
        botonEditar.click();

        WebElement campoCorreo = wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("email")));
        campoCorreo.click();
        campoCorreo.clear();
        campoCorreo.sendKeys("anaprueba2026correo.com");

        driver.findElement(By.xpath("(.//*[normalize-space(text()) and normalize-space(.)='Woah!'])[1]/following::button[1]")).click();

        assertTrue(driver.findElement(By.name("email")).isDisplayed());
    }

    @Test
    @Order(6)
    public void testBorrarUsuario() {
        WebElement botonBorrar = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//div[@id='root']/div/div[2]/table/tbody/tr[td[normalize-space(text())='" + CORREO_PRUEBA + "']]/td[5]/button[2]")));
        botonBorrar.click();

        WebElement botonConfirmar = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//div[contains(@class,'modal')]//button[normalize-space(text())='Yes']")));
        botonConfirmar.click();

        wait.until(ExpectedConditions.invisibilityOfElementLocated(
                By.xpath("//div[@id='root']/div/div[2]/table/tbody/tr/td[normalize-space(text())='" + CORREO_PRUEBA + "']")));
        assertFalse(driver.findElement(By.cssSelector("BODY")).getText().contains(CORREO_PRUEBA));
    }
}