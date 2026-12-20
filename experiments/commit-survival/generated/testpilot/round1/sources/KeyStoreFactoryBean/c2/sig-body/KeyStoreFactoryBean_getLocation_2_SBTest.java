package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyStoreFactoryBean_getLocation_2_SBTest {

    @Test
    public void testGetLocation() {
        // Create a new bean instance
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();

        // By default the location should be null (no location configured yet)
        assertNull("Location should be null before it is set", bean.getLocation());

        // Define a test location string (could be any valid location format)
        String testLocation = "classpath:my-test-keystore.jks";

        // Set the location on the bean – the typical setter used by Logback
        bean.setLocation(testLocation);

        // Verify that getLocation returns exactly the value that was set
        assertEquals("getLocation should return the value set via setLocation", testLocation, bean.getLocation());
    }
}
