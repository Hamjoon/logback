package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class KeyStoreFactoryBean_setPassword_9_STest {

    @Test
    public void testSetPassword() throws Exception {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();

        // first set a non‑null password
        String pwd = "mySecretPwd";
        bean.setPassword(pwd);

        // access the private field that stores the password
        Field passwordField = KeyStoreFactoryBean.class.getDeclaredField("password");
        passwordField.setAccessible(true);
        Object stored = passwordField.get(bean);

        // The implementation may store the password as a char[] or as a String.
        if (stored instanceof char[]) {
            assertArrayEquals(pwd.toCharArray(), (char[]) stored);
        } else if (stored instanceof String) {
            assertEquals(pwd, stored);
        } else {
            fail("Unexpected password field type: " + (stored == null ? "null" : stored.getClass()));
        }

        // now set a null password and verify the field becomes null
        bean.setPassword(null);
        stored = passwordField.get(bean);
        assertNull("Password field should be null after setting null", stored);
    }
}
