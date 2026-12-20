package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link KeyStoreFactoryBean#setPassword(String)}.
 */
public class KeyStoreFactoryBean_setPassword_9_SDTest {

    @Test
    public void testSetPassword() throws Exception {
        // Arrange
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();

        // Act – set a non‑null password
        String pwd = "mySecretPassword";
        bean.setPassword(pwd);

        // Assert – the private field 'password' should contain the same value
        Field passwordField = KeyStoreFactoryBean.class.getDeclaredField("password");
        passwordField.setAccessible(true);
        Object storedPwd = passwordField.get(bean);
        assertEquals("Password should be stored exactly as provided", pwd, storedPwd);

        // Act – set a null password
        bean.setPassword(null);

        // Assert – the field should now be null
        assertNull("Password should be null after setting null", passwordField.get(bean));
    }
}
