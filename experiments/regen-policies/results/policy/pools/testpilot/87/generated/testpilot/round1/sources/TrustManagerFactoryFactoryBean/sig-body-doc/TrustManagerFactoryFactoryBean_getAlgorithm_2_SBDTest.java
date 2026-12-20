package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import javax.net.ssl.TrustManagerFactory;

/**
 * Tests for {@link TrustManagerFactoryFactoryBean#getAlgorithm()}.
 */
public class TrustManagerFactoryFactoryBean_getAlgorithm_2_SBDTest {

    @Test
    public void testGetAlgorithm() {
        // Create a fresh bean – no algorithm configured yet.
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();

        // 1. When no algorithm is set the default algorithm should be returned.
        String expectedDefault = TrustManagerFactory.getDefaultAlgorithm();
        assertEquals("Expected default algorithm when none is configured",
                     expectedDefault, bean.getAlgorithm());

        // 2. After configuring an explicit algorithm the same value must be returned.
        String customAlg = "CustomAlg";
        bean.setAlgorithm(customAlg);
        assertEquals("Expected the explicitly configured algorithm to be returned",
                     customAlg, bean.getAlgorithm());
    }
}
