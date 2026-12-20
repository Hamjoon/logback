package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class KeyStoreFactoryBean_setPassword_9_SBTest {

    @Test
    public void testSetPassword() throws Exception {
        // Arrange
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();

        // Act & Assert for a non‑null password
        String pwd = "mySecretPassword";
        bean.setPassword(pwd);

        Field passwordField = KeyStoreFactoryBean.class.getDeclaredField("password");
        passwordField.setAccessible(true);
        Object storedPwd = passwordField.get(bean);
        assertEquals("Password should be stored correctly", pwd, storedPwd);

        // Act & Assert for a null password
        bean.setPassword(null);
        Object storedNullPwd = passwordField.get(bean);
        assertNull("Password should be null after setting null", storedNullPwd);
    }
}
