package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.TrustManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import javax.net.ssl.TrustManagerFactory;
import java.lang.reflect.Method;
import java.lang.reflect.Field;

/**
 * Tests for {@link TrustManagerFactoryFactoryBean#getAlgorithm()}.
 */
public class TrustManagerFactoryFactoryBean_getAlgorithm_2_SBDTest {

    @Test
    public void testGetAlgorithm() throws Exception {
        // Create the bean with no algorithm configured.
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();

        // 1. When algorithm is not set, the default algorithm should be returned.
        String defaultAlg = TrustManagerFactory.getDefaultAlgorithm();
        assertEquals("Expected default algorithm when none is configured", defaultAlg, bean.getAlgorithm());

        // 2. Configure a custom algorithm and verify that it is returned.
        String customAlg = "CustomAlg";

        // Try to use a public setter if it exists.
        try {
            Method setter = bean.getClass().getMethod("setAlgorithm", String.class);
            setter.invoke(bean, customAlg);
        } catch (NoSuchMethodException e) {
            // Fallback: set the private field directly via reflection.
            Field algField = bean.getClass().getDeclaredField("algorithm");
            algField.setAccessible(true);
            algField.set(bean, customAlg);
        }

        // Now the bean should return the custom algorithm.
        assertEquals("Expected the configured custom algorithm to be returned", customAlg, bean.getAlgorithm());
    }
}
