package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.TrustManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Unit test for {@link TrustManagerFactoryFactoryBean#setProvider(String)}.
 * The test verifies that the internal {@code provider} field is correctly
 * updated when the setter is invoked, including handling of {@code null}
 * values.
 */
public class TrustManagerFactoryFactoryBean_setProvider_5_SBDTest {

    @Test
    public void testSetProvider() throws Exception {
        // Arrange
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();

        // Act & Assert for a normal provider name
        String expectedProvider = "MyJSSEProvider";
        bean.setProvider(expectedProvider);
        Field providerField = TrustManagerFactoryFactoryBean.class.getDeclaredField("provider");
        providerField.setAccessible(true);
        Object actualProvider = providerField.get(bean);
        assertEquals("Provider should be set to the supplied value", expectedProvider, actualProvider);

        // Act & Assert for a null provider name
        bean.setProvider(null);
        Object actualProviderAfterNull = providerField.get(bean);
        assertNull("Provider should be null after setting null", actualProviderAfterNull);
    }
}
