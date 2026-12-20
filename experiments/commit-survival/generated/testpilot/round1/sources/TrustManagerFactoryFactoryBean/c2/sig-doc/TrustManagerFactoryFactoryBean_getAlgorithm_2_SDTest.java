package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import javax.net.ssl.TrustManagerFactory;

/**
 * Tests for {@link TrustManagerFactoryFactoryBean#getAlgorithm()}.
 */
public class TrustManagerFactoryFactoryBean_getAlgorithm_2_SDTest {

    @Test
    public void testGetAlgorithm() {
        // Create the bean with no algorithm configured.
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();

        // When no algorithm is set, the bean should return the default algorithm.
        String defaultAlg = TrustManagerFactory.getDefaultAlgorithm();
        assertEquals("Algorithm should be the default when none is configured",
                     defaultAlg, bean.getAlgorithm());

        // Configure a custom algorithm and verify that the getter returns it.
        String customAlg = "MyCustomAlg";
        bean.setAlgorithm(customAlg);
        assertEquals("Algorithm should reflect the value set via setAlgorithm",
                     customAlg, bean.getAlgorithm());
    }
}
