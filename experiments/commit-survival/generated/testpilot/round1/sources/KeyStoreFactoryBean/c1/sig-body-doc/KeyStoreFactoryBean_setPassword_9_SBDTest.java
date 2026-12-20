package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class KeyStoreFactoryBean_setPassword_9_SBDTest {

    @Test
    public void testSetPassword() throws Exception {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();

        // Verify that a non‑null password is stored correctly
        String password = "mySecretPassword";
        bean.setPassword(password);

        Field passwordField = KeyStoreFactoryBean.class.getDeclaredField("password");
        passwordField.setAccessible(true);
        Object storedValue = passwordField.get(bean);
        assertEquals("Password should be stored exactly as set", password, storedValue);

        // Verify that setting a null password clears the field
        bean.setPassword(null);
        assertNull("Password field should be null after setting null", passwordField.get(bean));
    }
}
