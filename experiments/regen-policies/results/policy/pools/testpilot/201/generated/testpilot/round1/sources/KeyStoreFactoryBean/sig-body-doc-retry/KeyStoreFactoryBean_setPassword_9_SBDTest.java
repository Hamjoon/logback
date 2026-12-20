package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyStoreFactoryBean_setPassword_9_SBDTest {

    @Test
    public void testSetPassword() {
        // Arrange
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        String expectedPassword = "mySecretPassword";

        // Act: set a non‑null password
        bean.setPassword(expectedPassword);

        // Assert: the password is stored correctly
        assertEquals("Password should be set to the provided value",
                expectedPassword, bean.getPassword());

        // Act: set a null password – according to KeyStoreFactoryBean's contract,
        // a null value resets the password to the default ("changeit").
        bean.setPassword(null);

        // Assert: the password field should now contain the default value
        assertEquals("Password should be reset to the default after setting null",
                "changeit", bean.getPassword());
    }
}
