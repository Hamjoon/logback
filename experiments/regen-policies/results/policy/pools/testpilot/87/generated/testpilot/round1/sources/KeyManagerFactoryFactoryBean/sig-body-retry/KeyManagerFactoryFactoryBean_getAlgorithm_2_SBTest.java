package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyManagerFactoryFactoryBean;
import org.junit.Test;

import javax.net.ssl.KeyManagerFactory; // corrected import

import static org.junit.Assert.*;

public class KeyManagerFactoryFactoryBean_getAlgorithm_2_SBTest {

    @Test
    public void testGetAlgorithm() {
        // Create the bean with no algorithm set – should fall back to the JDK default
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        String defaultAlg = KeyManagerFactory.getDefaultAlgorithm();
        assertEquals("When algorithm is null, getAlgorithm() should return the JDK default",
                defaultAlg, bean.getAlgorithm());

        // Now set a custom algorithm and verify that the getter returns it unchanged
        String customAlg = "MyCustomAlgorithm";
        bean.setAlgorithm(customAlg);
        assertEquals("When algorithm is explicitly set, getAlgorithm() should return that value",
                customAlg, bean.getAlgorithm());
    }
}
