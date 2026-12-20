package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class KeyStoreFactoryBean_setLocation_3_SBDTest {

    @Test
    public void testSetLocation() throws Exception {
        // Arrange
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        String expectedLocation = "classpath:mykeystore.jks";

        // Act – set a non‑null location
        bean.setLocation(expectedLocation);

        // Assert – the private field 'location' must contain the value we set
        Field locationField = KeyStoreFactoryBean.class.getDeclaredField("location");
        locationField.setAccessible(true);
        assertEquals("Location should be stored exactly as supplied", expectedLocation,
                locationField.get(bean));

        // Act – set a null location
        bean.setLocation(null);

        // Assert – the field should now be null
        assertNull("Location should be null after setting null", locationField.get(bean));
    }
}
