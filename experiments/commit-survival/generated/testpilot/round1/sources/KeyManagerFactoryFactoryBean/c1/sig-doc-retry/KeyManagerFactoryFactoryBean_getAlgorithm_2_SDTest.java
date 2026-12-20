package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import javax.net.ssl.KeyManagerFactory;

/**
 * Tests for {@link KeyManagerFactoryFactoryBean#getAlgorithm()}.
 */
public class KeyManagerFactoryFactoryBean_getAlgorithm_2_SDTest {

    @Test
    public void testGetAlgorithm() {
        // Create the bean with no explicit algorithm configured.
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();

        // The bean should return the JDK default algorithm.
        String expectedDefault = KeyManagerFactory.getDefaultAlgorithm();
        assertEquals("Default algorithm should be the JDK default", expectedDefault, bean.getAlgorithm());

        // Now configure a custom algorithm and verify that the getter reflects it.
        String customAlgorithm = "CustomAlg";
        bean.setAlgorithm(customAlgorithm);
        assertEquals("Algorithm should reflect the value set via setAlgorithm()", customAlgorithm, bean.getAlgorithm());
    }
}
