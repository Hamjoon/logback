package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import ch.qos.logback.core.net.ssl.SSL;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyStoreFactoryBean_getPassword_8_SDTest {

    @Test
    public void testGetPassword() {
        // Create a fresh bean – no password configured yet.
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();

        // The default password should be returned.
        assertEquals("When no password is set, the default must be used",
                SSL.DEFAULT_KEYSTORE_PASSWORD, bean.getPassword());

        // Configure a custom password.
        String customPassword = "mySecretPassword";
        bean.setPassword(customPassword);

        // The bean must now return the configured password.
        assertEquals("After setting a password, getPassword() must return it",
                customPassword, bean.getPassword());
    }
}
