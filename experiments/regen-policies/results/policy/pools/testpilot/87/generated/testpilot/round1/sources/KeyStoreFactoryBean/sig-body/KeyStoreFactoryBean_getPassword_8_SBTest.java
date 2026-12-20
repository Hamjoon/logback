package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import ch.qos.logback.core.net.ssl.SSL;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyStoreFactoryBean_getPassword_8_SBTest {

    @Test
    public void testGetPassword() {
        // Create the bean – initially the internal password field is null.
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();

        // 1️⃣ When no password has been supplied, the method must return the
        //    Logback default keystore password.
        assertEquals("When password is null, getPassword() should return the default",
                SSL.DEFAULT_KEYSTORE_PASSWORD,
                bean.getPassword());

        // 2️⃣ After a password is set via the public setter, the same value
        //    must be returned.
        String customPassword = "mySecretPassword";
        bean.setPassword(customPassword);
        assertEquals("When a password is set, getPassword() should return that value",
                customPassword,
                bean.getPassword());
    }
}
