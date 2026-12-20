package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class KeyManagerFactoryFactoryBean_setProvider_5_STest {

    @Test
    public void testSetProvider() {
        // Arrange
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        String expectedProvider = "SunJSSE";

        // Act – set a valid provider name
        bean.setProvider(expectedProvider);

        // Assert – the provider should be stored correctly
        assertEquals("Provider should be set to the given value", expectedProvider, bean.getProvider());

        // Act – set a null provider (the implementation accepts null)
        bean.setProvider(null);

        // Assert – the provider should now be null
        assertNull("Provider should be null after setting null", bean.getProvider());
    }
}
