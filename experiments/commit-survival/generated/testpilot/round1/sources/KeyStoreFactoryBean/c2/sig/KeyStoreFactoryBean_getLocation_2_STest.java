package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyStoreFactoryBean_getLocation_2_STest {

    @Test
    public void testGetLocation() {
        // Create a new bean instance
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();

        // By default the location should be null (no location configured)
        assertNull("Location should be null before it is set", bean.getLocation());

        // Define a sample location string
        String expectedLocation = "classpath:mykeystore.jks";

        // Set the location on the bean
        bean.setLocation(expectedLocation);

        // Verify that getLocation returns the value that was set
        assertEquals("getLocation should return the value set via setLocation",
                     expectedLocation, bean.getLocation());
    }
}
