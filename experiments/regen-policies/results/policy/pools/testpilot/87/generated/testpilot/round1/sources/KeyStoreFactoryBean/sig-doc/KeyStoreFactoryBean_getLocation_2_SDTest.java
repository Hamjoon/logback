package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyStoreFactoryBean_getLocation_2_SDTest {

    @Test
    public void testGetLocation() {
        // Create the bean under test
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();

        // Initially the location should be null
        assertNull("Location should be null before it is set", bean.getLocation());

        // Set a location and verify that the getter returns the same value
        String expectedLocation = "classpath:testkeystore.jks";
        bean.setLocation(expectedLocation);
        assertEquals("Getter should return the location that was set", expectedLocation, bean.getLocation());
    }
}
