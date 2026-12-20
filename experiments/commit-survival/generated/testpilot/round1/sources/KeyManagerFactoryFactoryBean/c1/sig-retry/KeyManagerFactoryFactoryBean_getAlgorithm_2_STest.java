package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import javax.net.ssl.KeyManagerFactory;

/**
 * Tests for {@link KeyManagerFactoryFactoryBean#getAlgorithm()}.
 */
public class KeyManagerFactoryFactoryBean_getAlgorithm_2_STest {

    @Test
    public void testGetAlgorithm() {
        // Create the bean with no explicit algorithm set.
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();

        // When no algorithm is configured the bean should fall back to the JDK default.
        String jdkDefault = KeyManagerFactory.getDefaultAlgorithm();
        assertEquals("Default algorithm should match JDK default", jdkDefault, bean.getAlgorithm());

        // Now configure a custom algorithm and verify that the getter returns it.
        String customAlg = "MyCustomAlgorithm";
        bean.setAlgorithm(customAlg);
        assertEquals("Getter should return the explicitly set algorithm", customAlg, bean.getAlgorithm());
    }
}
