package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

public class KeyStoreFactoryBean_getPassword_8_SDTest {

    @Test
    public void testGetPassword() {
        // Create the bean with no password configured.
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();

        // When no password is set, the default password defined in SSL should be returned.
        assertEquals(SSL.DEFAULT_KEYSTORE_PASSWORD, bean.getPassword());

        // Configure a custom password and verify that it is returned.
        String customPassword = "mySecretPassword";
        bean.setPassword(customPassword);
        assertEquals(customPassword, bean.getPassword());
    }
}
