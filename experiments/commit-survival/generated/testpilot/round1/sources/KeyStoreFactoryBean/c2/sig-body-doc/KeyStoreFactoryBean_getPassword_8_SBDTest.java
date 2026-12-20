package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import ch.qos.logback.core.net.ssl.SSL;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyStoreFactoryBean_getPassword_8_SBDTest {

    @Test
    public void testGetPassword() {
        // Create the bean with no password configured.
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();

        // When password is not set, the default password defined in SSL should be returned.
        assertEquals("Expected default password when none is configured",
                SSL.DEFAULT_KEYSTORE_PASSWORD, bean.getPassword());

        // Configure a custom password.
        String customPassword = "mySecretPassword";
        bean.setPassword(customPassword);

        // Now getPassword should return the custom value.
        assertEquals("Expected the custom password that was set",
                customPassword, bean.getPassword());
    }
}
