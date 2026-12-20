package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link KeyStoreFactoryBean#getLocation()}.
 */
public class KeyStoreFactoryBean_getLocation_2_STest {

    @Test
    public void testGetLocation() {
        // Create a fresh bean – the location should be null initially.
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        assertNull("Location should be null before it is set", bean.getLocation());

        // Set a location and verify that the getter returns exactly what was set.
        String expectedLocation = "classpath:mykeystore.jks";
        bean.setLocation(expectedLocation);
        assertThat("Getter should return the location that was set", bean.getLocation(),
                Matchers.is(expectedLocation));
    }
}
