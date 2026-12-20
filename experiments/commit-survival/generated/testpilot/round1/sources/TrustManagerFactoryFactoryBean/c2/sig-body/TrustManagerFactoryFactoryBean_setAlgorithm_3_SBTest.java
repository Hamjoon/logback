package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.TrustManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class TrustManagerFactoryFactoryBean_setAlgorithm_3_SBTest {

    @Test
    public void testSetAlgorithm() throws Exception {
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();

        // first set a non‑null algorithm and verify the internal field
        String algo1 = "MyAlgorithm";
        bean.setAlgorithm(algo1);

        Field algorithmField = TrustManagerFactoryFactoryBean.class.getDeclaredField("algorithm");
        algorithmField.setAccessible(true);
        Object storedValue1 = algorithmField.get(bean);
        assertEquals("Algorithm should be stored correctly", algo1, storedValue1);

        // now set null and verify the field becomes null
        bean.setAlgorithm(null);
        Object storedValue2 = algorithmField.get(bean);
        assertNull("Algorithm should be null after setting null", storedValue2);
    }
}
