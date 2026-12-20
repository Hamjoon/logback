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

        // Set a password and verify that getPassword returns the same value
        String expectedPassword = "s3cr3tP@ssw0rd";
        bean.setPassword(expectedPassword);
        assertEquals("Password returned by getPassword() should match the value set via setPassword()", 
                     expectedPassword, bean.getPassword());

        // Change the password to another value and verify again
        String newPassword = "anotherPassword";
        bean.setPassword(newPassword);
        assertEquals("Password should reflect the most recent value set", 
                     newPassword, bean.getPassword());

        // Finally, set the password to null and ensure getPassword returns null
        bean.setPassword(null);
        assertNull("Password should be null after being set to null", bean.getPassword());
    }
}
