package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyStoreFactoryBean_getLocation_2_STest {

    @Test
    public void testGetLocation() {
        // Create a fresh bean – location should be null initially
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        assertNull("Location must be null before it is set", bean.getLocation());

        // Set a location and verify that the getter returns the exact value
        String expectedLocation = "classpath:mykeystore.jks";
        bean.setLocation(expectedLocation);
        assertEquals("Getter should return the location that was set", expectedLocation, bean.getLocation());

        // Change the location to another value and verify again
        String anotherLocation = "/etc/ssl/keystore.p12";
        bean.setLocation(anotherLocation);
        assertEquals("Getter should reflect the most recent location set", anotherLocation, bean.getLocation());
    }
}
