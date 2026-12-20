package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import javax.net.ssl.KeyManagerFactory;   // corrected import

public class KeyManagerFactoryFactoryBean_getAlgorithm_2_SBTest {

    @Test
    public void testGetAlgorithm() {
        // Create bean with no algorithm set – should return the JDK default
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        String expectedDefault = KeyManagerFactory.getDefaultAlgorithm();
        assertEquals("When algorithm is null, getAlgorithm() should return the default algorithm",
                     expectedDefault, bean.getAlgorithm());

        // Set a custom algorithm and verify that the same value is returned
        String customAlg = "CustomAlgorithm";
        bean.setAlgorithm(customAlg);
        assertEquals("When algorithm is set, getAlgorithm() should return the set value",
                     customAlg, bean.getAlgorithm());
    }
}
