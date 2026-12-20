package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyStoreFactoryBean_getLocation_2_SBDTest {

    @Test
    public void testGetLocation() {
        // Arrange: create the bean and set a known location
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        String expectedLocation = "classpath:mykeystore.jks";
        bean.setLocation(expectedLocation);

        // Act: retrieve the location via the getter
        String actualLocation = bean.getLocation();

        // Assert: the getter should return exactly what was set
        assertEquals("The location returned by getLocation() should match the value set via setLocation()", 
                     expectedLocation, actualLocation);
    }
}
