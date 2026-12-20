package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link KeyStoreFactoryBean#getLocation()}.
 */
public class KeyStoreFactoryBean_getLocation_2_SDTest {

    @Test
    public void testGetLocation() {
        // Create the bean
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();

        // 1. When no location has been set, the getter should return null
        assertThat("Location should be null before it is set", bean.getLocation(), Matchers.nullValue());

        // 2. Set a location and verify the getter returns the exact value
        String expectedLocation = "classpath:mykeystore.jks";
        bean.setLocation(expectedLocation);
        assertThat("Location should match the value that was set", bean.getLocation(),
                Matchers.equalTo(expectedLocation));
    }
}
