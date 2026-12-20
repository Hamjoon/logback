package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import ch.qos.logback.core.util.LocationUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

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

        // Act: set a null password
        bean.setPassword(null);

        // Assert: the password field should now be null
        assertNull("Password should be null after setting null", bean.getPassword());
    }
}
