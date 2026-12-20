package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import java.security.KeyManagerFactory;

/**
 * Tests for {@link KeyManagerFactoryFactoryBean#getAlgorithm()}.
 */
public class KeyManagerFactoryFactoryBean_getAlgorithm_2_SBDTest {

    @Test
    public void testGetAlgorithm() {
        // Instance with no algorithm configured – should return the JDK default.
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        String defaultAlg = KeyManagerFactory.getDefaultAlgorithm();
        assertEquals("When no algorithm is set, getAlgorithm() should return the default algorithm",
                     defaultAlg, bean.getAlgorithm());

        // Configure a custom algorithm and verify that the same value is returned.
        String customAlg = "MyCustomAlg";
        bean.setAlgorithm(customAlg);
        assertEquals("When an algorithm is set, getAlgorithm() should return the configured value",
                     customAlg, bean.getAlgorithm());
    }
}
