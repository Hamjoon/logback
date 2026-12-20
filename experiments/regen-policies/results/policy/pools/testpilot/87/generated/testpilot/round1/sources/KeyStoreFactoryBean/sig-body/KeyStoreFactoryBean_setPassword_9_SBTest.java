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

        // Assert – use reflection to read the private field 'password'
        Field passwordField = KeyStoreFactoryBean.class.getDeclaredField("password");
        passwordField.setAccessible(true);
        Object actualPassword = passwordField.get(bean);

        assertEquals("The password field should contain the value passed to setPassword",
                     expectedPassword, actualPassword);
    }
}
