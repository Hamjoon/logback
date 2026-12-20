package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import ch.qos.logback.core.net.ssl.SSL;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyStoreFactoryBean_getPassword_8_SBTest {

    @Test
    public void testGetPassword() {
        // Create the bean with no password set
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();

        // When password is null the default should be returned
        assertEquals("Default password should be returned when none is set",
                SSL.DEFAULT_KEYSTORE_PASSWORD, bean.getPassword());

        // Set a custom password
        String customPassword = "mySecretPassword";
        bean.setPassword(customPassword);

        // The getter should now return the custom password
        assertEquals("Custom password should be returned after being set",
                customPassword, bean.getPassword());
    }
}
