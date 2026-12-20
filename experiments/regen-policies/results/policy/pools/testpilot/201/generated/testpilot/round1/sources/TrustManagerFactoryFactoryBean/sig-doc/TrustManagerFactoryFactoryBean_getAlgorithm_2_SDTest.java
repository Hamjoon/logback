package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

import java.security.cert.TrustManagerFactory;

/**
 * Tests for {@link TrustManagerFactoryFactoryBean#getAlgorithm()}.
 */
public class TrustManagerFactoryFactoryBean_getAlgorithm_2_SDTest {

    @Test
    public void testGetAlgorithm() {
        // 1. When no algorithm is configured the default algorithm should be returned.
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        String expectedDefault = TrustManagerFactory.getDefaultAlgorithm();
        assertEquals("Expected default algorithm when none is set", expectedDefault, bean.getAlgorithm());

        // 2. When an algorithm is explicitly configured, that value should be returned.
        String customAlg = "PKIX";
        bean.setAlgorithm(customAlg);
        assertEquals("Expected the explicitly configured algorithm to be returned", customAlg, bean.getAlgorithm());
    }
}
