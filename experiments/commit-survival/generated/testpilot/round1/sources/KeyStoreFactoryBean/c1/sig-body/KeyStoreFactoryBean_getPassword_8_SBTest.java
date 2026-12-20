package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import ch.qos.logback.core.net.ssl.SSL;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyStoreFactoryBean_getPassword_8_SBTest {

    @Test
    public void testGetPassword() {
        // Create a bean without setting a password – should return the default
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        assertEquals("When password is null the default should be returned",
                SSL.DEFAULT_KEYSTORE_PASSWORD, bean.getPassword());

        // Set a custom password and verify that it is returned
        String customPassword = "mySecretPassword";
        bean.setPassword(customPassword);
        assertEquals("When a password is set it should be returned unchanged",
                customPassword, bean.getPassword());
    }
}
