package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import javax.net.ssl.KeyManagerFactory;

/**
 * Tests for {@link KeyManagerFactoryFactoryBean#getAlgorithm()}.
 */
public class KeyManagerFactoryFactoryBean_getAlgorithm_2_STest {

    @Test
    public void testGetAlgorithm() {
        // Create the bean with no algorithm set – it should fall back to the JDK default.
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();

        String jdkDefault = KeyManagerFactory.getDefaultAlgorithm();
        assertEquals("When no algorithm is configured, the bean should return the JDK default algorithm",
                jdkDefault, bean.getAlgorithm());

        // Now configure a custom algorithm and verify that the getter returns it.
        String customAlg = "MyCustomAlgorithm";
        bean.setAlgorithm(customAlg);
        assertEquals("After setting a custom algorithm, the getter should return that value",
                customAlg, bean.getAlgorithm());
    }
}
