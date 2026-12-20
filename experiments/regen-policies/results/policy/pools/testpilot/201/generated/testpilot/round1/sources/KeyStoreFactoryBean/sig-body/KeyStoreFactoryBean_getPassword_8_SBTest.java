package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import ch.qos.logback.core.net.ssl.SSL;
import org.junit.Test;

import static org.junit.Assert.*;

public class KeyStoreFactoryBean_getPassword_8_SBTest {

    @Test
    public void testGetPassword() {
        // Create the bean without setting a password
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();

        // When password is null the default value should be returned
        String defaultPassword = bean.getPassword();
        assertEquals("When no password is set, the default keystore password should be returned",
                SSL.DEFAULT_KEYSTORE_PASSWORD, defaultPassword);

        // Now set a custom password and verify that it is returned unchanged
        String customPassword = "mySecretPwd123!";
        bean.setPassword(customPassword);
        String retrievedPassword = bean.getPassword();
        assertEquals("When a password is set, getPassword() should return the same value",
                customPassword, retrievedPassword);
    }
}
