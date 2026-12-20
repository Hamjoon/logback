package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import ch.qos.logback.core.util.LocationUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.lang.reflect.Field;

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

        // Assert that the field was set correctly
        assertEquals("The location field should be set to the provided value", expectedLocation, actualLocation);

        // Additional check: setting a null location should result in a null field value
        bean.setLocation(null);
        Object nullLocation = locationField.get(bean);
        assertNull("The location field should be null after setting null", nullLocation);
    }
}
