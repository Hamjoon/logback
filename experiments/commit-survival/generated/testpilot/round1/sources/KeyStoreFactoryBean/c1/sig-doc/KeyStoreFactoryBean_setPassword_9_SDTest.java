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

        // Act – set a non‑null password
        bean.setPassword("mySecret");

        // Assert – the private field 'password' must contain the same value
        Field passwordField = KeyStoreFactoryBean.class.getDeclaredField("password");
        passwordField.setAccessible(true);
        Object storedPassword = passwordField.get(bean);
        assertNotNull("Password field should not be null after setting a value", storedPassword);
        assertEquals("Password field should contain the value passed to setPassword", "mySecret", storedPassword);

        // Act – set a null password
        bean.setPassword(null);

        // Assert – the private field should now be null
        Object storedPasswordAfterNull = passwordField.get(bean);
        assertNull("Password field should be null after setting null", storedPasswordAfterNull);
    }
}
