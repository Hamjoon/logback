package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.TrustManagerFactoryFactoryBean;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class TrustManagerFactoryFactoryBean_setProvider_5_STest {

    @Test
    public void testSetProvider() throws Exception {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();

        // set a concrete provider name
        bean.setProvider("SUN");

        // verify the private field 'provider' now holds the supplied value
        Field providerField = TrustManagerFactoryFactoryBean.class.getDeclaredField("provider");
        providerField.setAccessible(true);
        Object providerValue = providerField.get(bean);
        assertEquals("SUN", providerValue);

        // also verify that setting the provider to null clears the field
        bean.setProvider(null);
        Object providerValueAfterNull = providerField.get(bean);
        assertNull(providerValueAfterNull);
    }
}
