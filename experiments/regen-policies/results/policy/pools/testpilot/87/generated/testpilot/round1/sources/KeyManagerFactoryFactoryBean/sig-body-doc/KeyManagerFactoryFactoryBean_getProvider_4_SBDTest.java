package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

public class KeyManagerFactoryFactoryBean_getProvider_4_SBDTest {

    @Test
    public void testGetProvider() {
        // Arrange: create the bean under test
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();

        // Act & Assert: default provider should be null (no provider set yet)
        assertNull("Provider should be null before it is set", bean.getProvider());

        // Arrange: set a known provider name
        String expectedProvider = "SunJSSE";
        bean.setProvider(expectedProvider);   // assumes a public setter exists

        // Act: retrieve the provider name
        String actualProvider = bean.getProvider();

        // Assert: the getter should return the value that was set
        assertEquals("Provider getter should return the value set via setter", expectedProvider, actualProvider);
    }
}
