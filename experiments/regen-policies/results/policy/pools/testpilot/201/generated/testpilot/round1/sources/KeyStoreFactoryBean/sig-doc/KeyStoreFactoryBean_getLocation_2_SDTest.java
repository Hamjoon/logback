package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyStoreFactoryBean_getLocation_2_SDTest {

    @Test
    public void testGetLocation() {
        // Create the bean under test
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();

        // By default the location should be null
        assertNull("Location should be null before it is set", bean.getLocation());

        // Define a sample location string (any valid resource identifier)
        String expectedLocation = "classpath:mykeystore.jks";

        // Set the location on the bean
        bean.setLocation(expectedLocation);

        // Verify that getLocation returns exactly what was set
        assertEquals("getLocation should return the value supplied via setLocation",
                     expectedLocation, bean.getLocation());
    }
}
