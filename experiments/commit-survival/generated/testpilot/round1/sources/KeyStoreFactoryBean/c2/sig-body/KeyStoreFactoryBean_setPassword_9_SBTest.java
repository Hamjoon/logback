package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Test class for {@link KeyStoreFactoryBean#setPassword(String)}.
 * The test verifies that the password field is correctly set via reflection,
 * since the class does not expose a public getter for the password.
 */
public class KeyStoreFactoryBean_setPassword_9_SBTest {

    @Test
    public void testSetPassword() throws Exception {
        // Arrange
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        String expectedPassword = "s3cr3tP@ssw0rd";

        // Act
        bean.setPassword(expectedPassword);

        // Assert – use reflection to read the private 'password' field
        Field passwordField = KeyStoreFactoryBean.class.getDeclaredField("password");
        passwordField.setAccessible(true);
        Object actualPassword = passwordField.get(bean);

        assertEquals("The password field should contain the value passed to setPassword",
                     expectedPassword, actualPassword);
    }
}
