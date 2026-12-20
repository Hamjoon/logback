package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import javax.net.ssl.TrustManagerFactory;

/**
 * Tests for {@link TrustManagerFactoryFactoryBean#getAlgorithm()}.
 */
public class TrustManagerFactoryFactoryBean_getAlgorithm_2_SBTest {

    @Test
    public void testGetAlgorithm() {
        // Create the bean – by default the internal algorithm field should be null.
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();

        // 1. When no algorithm is set, the method must return the JDK default.
        String expectedDefault = TrustManagerFactory.getDefaultAlgorithm();
        assertEquals("When algorithm is null, getAlgorithm() should return the default algorithm",
                     expectedDefault, bean.getAlgorithm());

        // 2. When an explicit algorithm is supplied, the method must return that value.
        String customAlg = "MyCustomAlgorithm";
        bean.setAlgorithm(customAlg);
        assertEquals("When algorithm is set, getAlgorithm() should return the supplied value",
                     customAlg, bean.getAlgorithm());
    }
}
