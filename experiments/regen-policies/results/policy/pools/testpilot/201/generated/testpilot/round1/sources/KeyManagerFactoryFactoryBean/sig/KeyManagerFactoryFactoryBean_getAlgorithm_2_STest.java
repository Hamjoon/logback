package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import java.security.KeyManagerFactory;

/**
 * Tests for {@link KeyManagerFactoryFactoryBean#getAlgorithm()}.
 */
public class KeyManagerFactoryFactoryBean_getAlgorithm_2_STest {

    @Test
    public void testGetAlgorithm() {
        // Create the bean with no explicit algorithm – it should fall back to the JDK default.
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        String jdkDefault = KeyManagerFactory.getDefaultAlgorithm();
        assertEquals("Default algorithm should match JDK default", jdkDefault, bean.getAlgorithm());

        // Now set a custom algorithm and verify that the getter returns the value we set.
        String customAlg = "MyCustomAlgorithm";
        bean.setAlgorithm(customAlg);
        assertEquals("Algorithm should reflect the value set via setter", customAlg, bean.getAlgorithm());
    }
}
