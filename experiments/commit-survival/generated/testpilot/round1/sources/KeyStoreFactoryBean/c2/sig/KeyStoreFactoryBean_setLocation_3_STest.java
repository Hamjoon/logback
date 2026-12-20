package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import ch.qos.logback.core.util.LocationUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link KeyStoreFactoryBean#setLocation(String)}.
 */
public class KeyStoreFactoryBean_setLocation_3_STest {

    @Test
    public void testSetLocation() throws Exception {
        // Arrange
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        String expectedLocation = "classpath:test.jks";

        // Act
        bean.setLocation(expectedLocation);

        // Assert – use reflection to verify the private field was set correctly
        Field locationField = KeyStoreFactoryBean.class.getDeclaredField("location");
        locationField.setAccessible(true);
        Object actualLocation = locationField.get(bean);

        assertEquals("The location field should be set to the value passed to setLocation",
                     expectedLocation, actualLocation);
    }
}
