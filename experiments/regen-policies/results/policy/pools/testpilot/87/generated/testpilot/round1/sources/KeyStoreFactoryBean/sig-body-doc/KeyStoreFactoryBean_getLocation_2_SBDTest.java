package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyStoreFactoryBean_getLocation_2_SBDTest {

    @Test
    public void testGetLocation() {
        // Create the bean under test
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();

        // 1. Verify the default state – location should be null before any configuration
        assertNull("Location should be null before being set", bean.getLocation());

        // 2. Set a known location string
        String expectedLocation = "classpath:mykeystore.jks";
        bean.setLocation(expectedLocation);

        // 3. Verify that getLocation returns exactly the value that was set
        assertEquals("Location should return the value set via setLocation",
                     expectedLocation, bean.getLocation());
    }
}
