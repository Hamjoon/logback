package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.TrustManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import javax.net.ssl.TrustManagerFactory;

/**
 * Tests for {@link TrustManagerFactoryFactoryBean#getAlgorithm()}.
 */
public class TrustManagerFactoryFactoryBean_getAlgorithm_2_SDTest {

    @Test
    public void testGetAlgorithm() {
        // Create the bean without configuring an algorithm.
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();

        // When no algorithm is set, the default algorithm should be returned.
        String expectedDefault = TrustManagerFactory.getDefaultAlgorithm();
        assertEquals("Expected default algorithm when none is configured",
                     expectedDefault, bean.getAlgorithm());

        // Configure a custom algorithm and verify that it is returned.
        String customAlgorithm = "CustomAlg";
        bean.setAlgorithm(customAlgorithm);
        assertEquals("Expected the configured custom algorithm to be returned",
                     customAlgorithm, bean.getAlgorithm());
    }
}
