package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Unit test for {@link SSLContextFactoryBean#setProvider(String)}.
 * The test verifies that the private {@code provider} field is correctly
 * updated when the setter is invoked.  Reflection is used because the
 * field is package‑private / private and no public getter is available.
 */
public class SSLContextFactoryBean_setProvider_15_SBDTest {

    @Test
    public void testSetProvider() throws Exception {
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // first scenario: a normal non‑null provider name
        String expectedProvider = "MyCustomProvider";
        bean.setProvider(expectedProvider);

        Field providerField = SSLContextFactoryBean.class.getDeclaredField("provider");
        providerField.setAccessible(true);
        Object actual = providerField.get(bean);
        assertEquals("Provider should be set to the supplied value", expectedProvider, actual);

        // second scenario: setting the provider to null should store null
        bean.setProvider(null);
        actual = providerField.get(bean);
        assertNull("Provider should be null after setting null", actual);
    }
}
