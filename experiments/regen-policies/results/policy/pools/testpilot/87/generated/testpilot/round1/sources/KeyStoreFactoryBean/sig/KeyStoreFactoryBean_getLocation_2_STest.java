package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyStoreFactoryBean_getLocation_2_STest {

    @Test
    public void testGetLocation() {
        // When no location is set, the getter should return null
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        assertNull("Location should be null before it is set", bean.getLocation());

        // After setting a location, the getter must return the exact value supplied
        String expectedLocation = "file:/tmp/keystore.jks";
        bean.setLocation(expectedLocation);
        assertEquals("Location should match the value set via setLocation()", expectedLocation, bean.getLocation());
    }
}
