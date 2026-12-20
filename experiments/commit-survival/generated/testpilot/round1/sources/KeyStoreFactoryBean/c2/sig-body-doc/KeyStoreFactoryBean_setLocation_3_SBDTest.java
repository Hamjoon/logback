package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Unit test for {@link KeyStoreFactoryBean#setLocation(String)}.
 * The test verifies that the supplied location string is stored
 * correctly in the private {@code location} field of the bean.
 */
public class KeyStoreFactoryBean_setLocation_3_SBDTest {

    @Test
    public void testSetLocation() throws Exception {
        // Arrange
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        String expectedLocation = "classpath:mykeystore.jks";

        // Act
        bean.setLocation(expectedLocation);

        // Assert – use reflection to read the private field
        Field locationField = KeyStoreFactoryBean.class.getDeclaredField("location");
        locationField.setAccessible(true);
        Object actual = locationField.get(bean);

        assertEquals("The location field should contain the value passed to setLocation",
                     expectedLocation, actual);
    }
}
