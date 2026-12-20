package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import ch.qos.logback.core.net.ssl.SSL;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyStoreFactoryBean_getPassword_8_SDTest {

    @Test
    public void testGetPassword() {
        // Create a fresh bean – no password has been configured yet.
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();

        // The default password defined in SSL should be returned.
        assertEquals("When no password is set, the default should be returned",
                SSL.DEFAULT_KEYSTORE_PASSWORD, bean.getPassword());

        // Configure a custom password.
        String customPassword = "mySecretPassword123";
        bean.setPassword(customPassword);

        // Now getPassword() must return the value we just set.
        assertEquals("When a password is configured, it should be returned unchanged",
                customPassword, bean.getPassword());
    }
}
