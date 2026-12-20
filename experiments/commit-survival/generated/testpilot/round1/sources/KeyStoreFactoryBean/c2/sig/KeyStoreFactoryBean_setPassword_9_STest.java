package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Arrays;

public class KeyStoreFactoryBean_setPassword_9_STest {

    @Test
    public void testSetPassword() throws Exception {
        // Arrange
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        String expectedPassword = "mySecretPassword";

        // Act
        bean.setPassword(expectedPassword);

        // Assert – use reflection to verify the private field was set correctly
        Field passwordField = KeyStoreFactoryBean.class.getDeclaredField("password");
        passwordField.setAccessible(true);
        Object actual = passwordField.get(bean);

        if (actual instanceof char[]) {
            // Some implementations store the password as a char[]
            assertArrayEquals(expectedPassword.toCharArray(), (char[]) actual);
        } else {
            // Fallback to String comparison
            assertEquals(expectedPassword, actual);
        }
    }
}
