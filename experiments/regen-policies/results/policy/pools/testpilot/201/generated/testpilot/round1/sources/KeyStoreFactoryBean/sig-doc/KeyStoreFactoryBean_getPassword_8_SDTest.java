package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import ch.qos.logback.core.net.ssl.SSL;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyStoreFactoryBean_getPassword_8_SDTest {

    @Test
    public void testGetPassword() {
        // Create the bean without configuring a password.
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();

        // When no password is set, the default password defined in SSL should be returned.
        String defaultPassword = bean.getPassword();
        assertEquals("When no password is configured, the default should be returned",
                SSL.DEFAULT_KEYSTORE_PASSWORD, defaultPassword);

        // Configure a custom password.
        String customPassword = "mySecretPassword";
        bean.setPassword(customPassword);

        // The getter should now return the custom password.
        String retrievedPassword = bean.getPassword();
        assertEquals("After setting a password, getPassword() should return the configured value",
                customPassword, retrievedPassword);
    }
}
