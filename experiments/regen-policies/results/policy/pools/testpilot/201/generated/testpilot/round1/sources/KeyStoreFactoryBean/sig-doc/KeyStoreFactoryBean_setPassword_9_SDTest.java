package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class KeyStoreFactoryBean_setPassword_9_SDTest {

    @Test
    public void testSetPassword() throws Exception {
        // Arrange
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        String expectedPassword = "mySecretPassword";

        // Act – set a non‑null password
        bean.setPassword(expectedPassword);

        // Assert – the private field 'password' should contain the value we set
        Field passwordField = KeyStoreFactoryBean.class.getDeclaredField("password");
        passwordField.setAccessible(true);
        Object actual = passwordField.get(bean);
        assertEquals("Password should be stored correctly", expectedPassword, actual);

        // Act – set a null password
        bean.setPassword(null);

        // Assert – the field should now be null
        assertNull("Password should be null after setting null", passwordField.get(bean));
    }
}
