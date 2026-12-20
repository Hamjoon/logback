package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class KeyStoreFactoryBean_setPassword_9_SDTest {

    /**
     * Retrieves the private field that stores the password characters.
     * In different Logback versions the field name may be {@code passwordChars}
     * or {@code passwordCharArray}. This helper abstracts that difference.
     */
    private static Field getPasswordCharsField() throws NoSuchFieldException {
        try {
            Field f = KeyStoreFactoryBean.class.getDeclaredField("passwordChars");
            f.setAccessible(true);
            return f;
        } catch (NoSuchFieldException e) {
            // fallback for older/newer Logback releases
            Field f = KeyStoreFactoryBean.class.getDeclaredField("passwordCharArray");
            f.setAccessible(true);
            return f;
        }
    }

    @Test
    public void testSetPassword() throws Exception {
        // ----- scenario 1: non‑null password -----
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        String secret = "s3cr3tP@ss";
        bean.setPassword(secret);

        // access private 'password' field via reflection
        Field passwordField = KeyStoreFactoryBean.class.getDeclaredField("password");
        passwordField.setAccessible(true);
        String storedPassword = (String) passwordField.get(bean);
        assertEquals("Password field should contain the value passed to setPassword",
                secret, storedPassword);

        // access the private password‑char array field (name may vary)
        Field passwordCharsField = getPasswordCharsField();
        char[] storedChars = (char[]) passwordCharsField.get(bean);
        assertArrayEquals("Password chars should match the password string's characters",
                secret.toCharArray(), storedChars);

        // ----- scenario 2: null password -----
        KeyStoreFactoryBean beanNull = new KeyStoreFactoryBean();
        beanNull.setPassword(null);

        String storedPasswordNull = (String) passwordField.get(beanNull);
        assertNull("Password field should be null when setPassword(null) is called",
                storedPasswordNull);

        char[] storedCharsNull = (char[]) passwordCharsField.get(beanNull);
        assertNull("Password chars should be null when setPassword(null) is called",
                storedCharsNull);
    }
}
