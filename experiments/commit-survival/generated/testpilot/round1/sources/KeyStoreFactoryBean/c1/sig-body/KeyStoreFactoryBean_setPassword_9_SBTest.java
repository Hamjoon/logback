package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link KeyStoreFactoryBean#setPassword(String)}.
 */
public class KeyStoreFactoryBean_setPassword_9_SBTest {

    @Test
    public void testSetPassword() throws Exception {
        // Arrange
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        String expectedPassword = "mySecretPassword";

        // Act
        bean.setPassword(expectedPassword);

        // Assert: use reflection to verify the private field was set correctly
        Field passwordField = KeyStoreFactoryBean.class.getDeclaredField("password");
        passwordField.setAccessible(true);
        Object actualPassword = passwordField.get(bean);

        assertEquals("Password field should be set to the value passed to setPassword",
                     expectedPassword, actualPassword);
    }
}
