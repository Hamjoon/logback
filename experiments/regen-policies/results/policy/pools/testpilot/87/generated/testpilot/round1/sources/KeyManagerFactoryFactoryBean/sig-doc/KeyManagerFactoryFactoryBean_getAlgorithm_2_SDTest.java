package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.security.KeyManagerFactory;

/**
 * Tests for {@link KeyManagerFactoryFactoryBean#getAlgorithm()}.
 */
public class KeyManagerFactoryFactoryBean_getAlgorithm_2_SDTest {

    @Test
    public void testGetAlgorithm() {
        // Create the bean with no algorithm configured.
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();

        // When no algorithm is set, the default algorithm from KeyManagerFactory should be returned.
        String expectedDefault = KeyManagerFactory.getDefaultAlgorithm();
        assertEquals("Expected default algorithm when none is configured", expectedDefault, bean.getAlgorithm());

        // Configure a custom algorithm and verify that the getter returns it.
        String customAlgorithm = "CustomAlg";
        bean.setAlgorithm(customAlgorithm);
        assertEquals("Expected the configured custom algorithm to be returned", customAlgorithm, bean.getAlgorithm());
    }
}
