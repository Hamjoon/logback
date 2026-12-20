package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyStoreFactoryBean_getLocation_2_SBTest {

    @Test
    public void testGetLocation() {
        // Create the bean under test
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();

        // By default the location should be null (no value has been set yet)
        assertNull("Location should be null before it is set", bean.getLocation());

        // Define a sample location string and set it on the bean
        String expectedLocation = "classpath:mykeystore.jks";
        bean.setLocation(expectedLocation);

        // Verify that the getter returns exactly the value that was set
        assertEquals("Getter should return the location that was set", expectedLocation, bean.getLocation());
    }
}
