package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class KeyStoreFactoryBean_setPassword_9_SDTest {

    @Test
    public void testSetPassword() throws Exception {
        // ----- scenario 1: non‑null password -----
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        String secret = "s3cr3tP@ss";
        bean.setPassword(secret);

        // access private fields via reflection
        Field passwordField = KeyStoreFactoryBean.class.getDeclaredField("password");
        passwordField.setAccessible(true);
        String storedPassword = (String) passwordField.get(bean);
        assertEquals("Password field should contain the value passed to setPassword", secret, storedPassword);

        Field passwordCharsField = KeyStoreFactoryBean.class.getDeclaredField("passwordChars");
        passwordCharsField.setAccessible(true);
        char[] storedChars = (char[]) passwordCharsField.get(bean);
        assertArrayEquals("Password chars should match the password string's characters",
                secret.toCharArray(), storedChars);

        // ----- scenario 2: null password -----
        KeyStoreFactoryBean beanNull = new KeyStoreFactoryBean();
        beanNull.setPassword(null);

        String storedPasswordNull = (String) passwordField.get(beanNull);
        assertNull("Password field should be null when setPassword(null) is called", storedPasswordNull);

        char[] storedCharsNull = (char[]) passwordCharsField.get(beanNull);
        assertNull("Password chars should be null when setPassword(null) is called", storedCharsNull);
    }
}
