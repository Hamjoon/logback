package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import ch.qos.logback.core.net.ssl.SSL;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyStoreFactoryBean_getPassword_8_SBDTest {

    @Test
    public void testGetPassword() {
        // Create a new factory bean without configuring a password.
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();

        // When no password is set, the default password defined in SSL should be returned.
        String defaultPassword = SSL.DEFAULT_KEYSTORE_PASSWORD;
        assertEquals("Expected default password when none is configured", defaultPassword, bean.getPassword());

        // Configure a custom password.
        String customPassword = "mySecretPassword";
        bean.setPassword(customPassword);

        // Now getPassword() should return the custom password.
        assertEquals("Expected the custom password after it has been set", customPassword, bean.getPassword());
    }
}
