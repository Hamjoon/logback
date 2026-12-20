package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class SSLContextFactoryBean_setProvider_15_SBTest {

    @Test
    public void testSetProvider() throws Exception {
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // set a non‑null provider and verify the private field is updated
        String expectedProvider = "TestProvider";
        bean.setProvider(expectedProvider);

        Field providerField = SSLContextFactoryBean.class.getDeclaredField("provider");
        providerField.setAccessible(true);
        Object actualProvider = providerField.get(bean);
        assertEquals("Provider should be set to the value passed to setProvider()", 
                     expectedProvider, actualProvider);

        // set a null provider and verify the field becomes null
        bean.setProvider(null);
        assertNull("Provider should be null after setting null", providerField.get(bean));
    }
}
