package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.TrustManagerFactoryFactoryBean;
import org.junit.Test;

import javax.net.ssl.TrustManagerFactory;

import static org.junit.Assert.*;

public class TrustManagerFactoryFactoryBean_setAlgorithm_3_SDTest {

    @Test
    public void testSetAlgorithm() throws Exception {
        // 1. Verify the default algorithm is used when none is set
        TrustManagerFactoryFactoryBean defaultBean = new TrustManagerFactoryFactoryBean();
        defaultBean.afterPropertiesSet(); // initialise the bean
        TrustManagerFactory defaultFactory = defaultBean.getObject();
        String expectedDefaultAlg = TrustManagerFactory.getDefaultAlgorithm();
        assertEquals("Default algorithm should match TrustManagerFactory.getDefaultAlgorithm()",
                expectedDefaultAlg, defaultFactory.getAlgorithm());

        // 2. Set a custom algorithm and verify it is honoured
        String customAlg = "PKIX";
        TrustManagerFactoryFactoryBean customBean = new TrustManagerFactoryFactoryBean();
        customBean.setAlgorithm(customAlg);
        customBean.afterPropertiesSet(); // initialise the bean with the custom algorithm
        TrustManagerFactory customFactory = customBean.getObject();
        assertEquals("Custom algorithm should be applied to the created TrustManagerFactory",
                customAlg, customFactory.getAlgorithm());
    }
}
