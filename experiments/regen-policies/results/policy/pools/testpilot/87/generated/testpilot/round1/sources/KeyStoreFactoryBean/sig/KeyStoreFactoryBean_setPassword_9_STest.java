package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class KeyStoreFactoryBean_setPassword_9_STest {

    @Test
    public void testSetPassword() throws Exception {
        // Arrange
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();

        // Act – set a non‑null password
        String expectedPassword = "mySecretPassword";
        bean.setPassword(expectedPassword);

        // Assert – the private field 'password' should contain the value we set
        Field passwordField = KeyStoreFactoryBean.class.getDeclaredField("password");
        passwordField.setAccessible(true);
        Object actualPassword = passwordField.get(bean);
        assertEquals("Password should be stored correctly", expectedPassword, actualPassword);

        // Act – set a null password
        bean.setPassword(null);

        // Assert – the private field should now be null
        Object nullPassword = passwordField.get(bean);
        assertNull("Password should be null after setting null", nullPassword);
    }
}
