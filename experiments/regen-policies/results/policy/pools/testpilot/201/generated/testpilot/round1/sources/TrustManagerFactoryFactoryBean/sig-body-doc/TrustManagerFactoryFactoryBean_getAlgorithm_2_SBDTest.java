package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

import javax.net.ssl.TrustManagerFactory;

/**
 * Tests for {@link TrustManagerFactoryFactoryBean#getAlgorithm()}.
 */
public class TrustManagerFactoryFactoryBean_getAlgorithm_2_SBDTest {

    @Test
    public void testGetAlgorithm() throws Exception {
        // Create the bean instance
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();

        // 1. When no algorithm is configured the default algorithm should be returned
        String expectedDefault = TrustManagerFactory.getDefaultAlgorithm();
        assertEquals("Expected default algorithm when none is set", expectedDefault, bean.getAlgorithm());

        // 2. When an algorithm is explicitly configured it should be returned unchanged
        String customAlgorithm = "CustomAlgorithm";
        // Try to use a public setter if it exists; otherwise fall back to reflection
        try {
            bean.getClass().getMethod("setAlgorithm", String.class).invoke(bean, customAlgorithm);
        } catch (NoSuchMethodException e) {
            // No public setter – set the private field directly via reflection
            java.lang.reflect.Field algField = bean.getClass().getDeclaredField("algorithm");
            algField.setAccessible(true);
            algField.set(bean, customAlgorithm);
        }

        assertEquals("Expected the explicitly configured algorithm to be returned",
                customAlgorithm, bean.getAlgorithm());
    }
}
