package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.TrustManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import javax.net.ssl.TrustManagerFactory;

/**
 * Tests for {@link TrustManagerFactoryFactoryBean#getAlgorithm()}.
 */
public class TrustManagerFactoryFactoryBean_getAlgorithm_2_SBTest {

    @Test
    public void testGetAlgorithm() {
        // Create the bean with no algorithm set (default state)
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();

        // When algorithm is null, the method should return the JDK default algorithm
        String expectedDefault = TrustManagerFactory.getDefaultAlgorithm();
        assertEquals("Algorithm should default to TrustManagerFactory.getDefaultAlgorithm()",
                expectedDefault, bean.getAlgorithm());

        // Set a custom algorithm and verify that the getter returns the same value
        String customAlgorithm = "MyCustomAlgorithm";
        bean.setAlgorithm(customAlgorithm);
        assertEquals("Algorithm should return the value set via setAlgorithm()", 
                customAlgorithm, bean.getAlgorithm());
    }
}
