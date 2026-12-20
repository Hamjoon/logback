package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyStoreFactoryBean_getLocation_2_SBTest {

    @Test
    public void testGetLocation() {
        // Create the bean instance
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();

        // Verify default state (no location set)
        assertNull("Location should be null before it is set", bean.getLocation());

        // Define a test location string
        String testLocation = "classpath:mykeystore.jks";

        // Set the location using the bean's setter (assumed to exist)
        bean.setLocation(testLocation);

        // Verify that getLocation returns the exact value that was set
        assertEquals("getLocation should return the value set via setLocation", testLocation, bean.getLocation());
    }
}
