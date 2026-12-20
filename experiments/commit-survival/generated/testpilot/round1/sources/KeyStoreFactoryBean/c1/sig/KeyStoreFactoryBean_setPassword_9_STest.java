package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link KeyStoreFactoryBean#setPassword(String)}.
 */
public class KeyStoreFactoryBean_setPassword_9_STest {

    @Test
    public void testSetPassword() throws Exception {
        // Arrange
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();

        // Act & Assert – non‑null password
        String password = "s3cr3tP@ssw0rd";
        bean.setPassword(password);

        Field passwordField = KeyStoreFactoryBean.class.getDeclaredField("password");
        passwordField.setAccessible(true);
        Object storedValue = passwordField.get(bean);
        assertEquals("Password should be stored exactly as supplied", password, storedValue);

        // Act & Assert – null password
        bean.setPassword(null);
        Object storedAfterNull = passwordField.get(bean);
        assertNull("Password field should be null after setting null", storedAfterNull);
    }
}
