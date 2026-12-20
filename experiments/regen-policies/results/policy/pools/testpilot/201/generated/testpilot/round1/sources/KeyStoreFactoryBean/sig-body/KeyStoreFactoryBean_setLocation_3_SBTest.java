package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link KeyStoreFactoryBean#setLocation(String)}.
 * The test verifies that the supplied location string is stored
 * correctly in the private {@code location} field.
 */
public class KeyStoreFactoryBean_setLocation_3_SBTest {

    @Test
    public void testSetLocation() throws Exception {
        // Arrange
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        String expectedLocation = "classpath:mykeystore.jks";

        // Act
        bean.setLocation(expectedLocation);

        // Use reflection to read the private 'location' field
        Field locationField = KeyStoreFactoryBean.class.getDeclaredField("location");
        locationField.setAccessible(true);
        Object actualLocation = locationField.get(bean);

        // Assert
        assertEquals("The location field should contain the value passed to setLocation",
                     expectedLocation, actualLocation);

        // Additional check: setting a different value (including null) works as well
        bean.setLocation(null);
        Object nullLocation = locationField.get(bean);
        assertNull("The location field should be null after setting null", nullLocation);
    }
}
