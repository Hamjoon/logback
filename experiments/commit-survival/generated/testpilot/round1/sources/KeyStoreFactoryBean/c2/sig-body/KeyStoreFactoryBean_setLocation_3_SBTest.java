package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link KeyStoreFactoryBean#setLocation(String)}.
 */
public class KeyStoreFactoryBean_setLocation_3_SBTest {

    @Test
    public void testSetLocation() throws Exception {
        // Arrange
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        String expectedLocation = "file:/tmp/keystore.jks";

        // Act
        bean.setLocation(expectedLocation);

        // Assert – use reflection to read the private 'location' field
        Field locationField = KeyStoreFactoryBean.class.getDeclaredField("location");
        locationField.setAccessible(true);
        Object actual = locationField.get(bean);

        assertEquals("The location field should be set to the supplied value",
                     expectedLocation, actual);
    }
}
