package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.TrustManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link TrustManagerFactoryFactoryBean#setProvider(String)}.
 */
public class TrustManagerFactoryFactoryBean_setProvider_5_SBDTest {

    @Test
    public void testSetProvider() throws Exception {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();

        // first, set a non‑null provider and verify the internal state
        String providerName = "MyJSSEProvider";
        bean.setProvider(providerName);

        Field providerField = TrustManagerFactoryFactoryBean.class.getDeclaredField("provider");
        providerField.setAccessible(true);
        Object actual = providerField.get(bean);
        assertEquals("Provider should be set to the supplied value", providerName, actual);

        // then, set a null provider and verify that the field is cleared
        bean.setProvider(null);
        Object actualAfterNull = providerField.get(bean);
        assertNull("Provider should be null after setting null", actualAfterNull);
    }
}
