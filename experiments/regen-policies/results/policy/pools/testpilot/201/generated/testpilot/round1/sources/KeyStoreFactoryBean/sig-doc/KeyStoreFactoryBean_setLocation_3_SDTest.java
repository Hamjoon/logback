package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link KeyStoreFactoryBean#setLocation(String)}.
 */
public class KeyStoreFactoryBean_setLocation_3_SDTest {

    @Test
    public void testSetLocation() throws Exception {
        // Arrange
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        String expectedLocation = "classpath:test-keystore.jks";

        // Act
        bean.setLocation(expectedLocation);

        // Assert – use reflection to verify the private 'location' field was set correctly
        Field locationField = KeyStoreFactoryBean.class.getDeclaredField("location");
        locationField.setAccessible(true);
        String actualLocation = (String) locationField.get(bean);

        assertEquals("The location field should contain the value passed to setLocation",
                     expectedLocation, actualLocation);
    }
}
