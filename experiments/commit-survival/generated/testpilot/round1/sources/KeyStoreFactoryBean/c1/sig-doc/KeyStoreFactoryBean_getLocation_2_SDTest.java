package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyStoreFactoryBean_getLocation_2_SDTest {

    @Test
    public void testGetLocation() {
        // Create the bean – by default the location should be null
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        assertNull("Location must be null before it is set", bean.getLocation());

        // Define a sample location and set it
        String expectedLocation = "classpath:mykeystore.jks";
        bean.setLocation(expectedLocation);

        // Verify that getLocation returns exactly what we set
        assertEquals("getLocation should return the value supplied via setLocation",
                     expectedLocation, bean.getLocation());
    }
}
