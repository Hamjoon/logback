package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link KeyStoreFactoryBean#setLocation(String)}.
 * The test verifies that the supplied location string is stored
 * in the private {@code location} field of the bean.
 */
public class KeyStoreFactoryBean_setLocation_3_STest {

    @Test
    public void testSetLocation() throws Exception {
        // Arrange
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        String expectedLocation = "classpath:testkeystore.jks";

        // Act
        bean.setLocation(expectedLocation);

        // Assert – use reflection to read the private field
        Field locationField = KeyStoreFactoryBean.class.getDeclaredField("location");
        locationField.setAccessible(true);
        String actualLocation = (String) locationField.get(bean);
        assertEquals("The location set via setLocation should be stored in the private field",
                     expectedLocation, actualLocation);
    }
}
