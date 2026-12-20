package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyStoreFactoryBean_getPassword_8_STest {

    @Test
    public void testGetPassword() {
        // Create a new instance of the bean
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();

        // By default the password should be the default value used by the bean ("changeit")
        assertEquals("Password should be the default value before it is set",
                     "changeit", bean.getPassword());

        // Set a password and verify that the getter returns the same value
        String expectedPassword = "mySecretPassword";
        bean.setPassword(expectedPassword);
        assertEquals("Password returned by getPassword() does not match the value set via setPassword()",
                     expectedPassword, bean.getPassword());

        // Change the password to a different value and verify again
        String newPassword = "anotherPassword";
        bean.setPassword(newPassword);
        assertEquals("Password should reflect the most recent value set",
                     newPassword, bean.getPassword());
    }
}
