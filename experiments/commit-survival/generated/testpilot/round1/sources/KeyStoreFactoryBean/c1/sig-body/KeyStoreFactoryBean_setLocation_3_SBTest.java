package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

public class KeyStoreFactoryBean_setLocation_3_SBTest {

    @Test
    public void testSetLocation() throws Exception {
        // Arrange
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        String expectedLocation = "classpath:mykeystore.jks";

        // Act
        bean.setLocation(expectedLocation);

        // Assert – verify the private field was updated
        Field locationField = KeyStoreFactoryBean.class.getDeclaredField("location");
        locationField.setAccessible(true);
        String actualLocation = (String) locationField.get(bean);
        assertEquals("The location should be set to the value passed to setLocation()", 
                     expectedLocation, actualLocation);
    }
}
