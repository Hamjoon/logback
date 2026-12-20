package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.TrustManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import javax.net.ssl.TrustManagerFactory;

public class TrustManagerFactoryFactoryBean_getAlgorithm_2_SBTest {

    @Test
    public void testGetAlgorithm() {
        // Create the bean instance
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();

        // 1. When no algorithm is set, it should return the default algorithm
        String defaultAlg = TrustManagerFactory.getDefaultAlgorithm();
        assertEquals("Expected default algorithm when none is set", defaultAlg, bean.getAlgorithm());

        // 2. After setting a custom algorithm, getAlgorithm should return that value
        String customAlg = "MyCustomAlgorithm";
        bean.setAlgorithm(customAlg);
        assertEquals("Expected the custom algorithm after it is set", customAlg, bean.getAlgorithm());
    }
}
