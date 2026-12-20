package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.TrustManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import javax.net.ssl.TrustManagerFactory;

public class TrustManagerFactoryFactoryBean_getAlgorithm_2_SBTest {

    @Test
    public void testGetAlgorithm() {
        // Create bean with no algorithm set – should return the default algorithm
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        String expectedDefault = TrustManagerFactory.getDefaultAlgorithm();
        assertEquals("When algorithm is null, getAlgorithm() should return the default algorithm",
                     expectedDefault, bean.getAlgorithm());

        // Set a custom algorithm and verify that getAlgorithm() returns it
        String customAlgorithm = "CustomAlgorithm";
        bean.setAlgorithm(customAlgorithm);
        assertEquals("When algorithm is set, getAlgorithm() should return the set value",
                     customAlgorithm, bean.getAlgorithm());
    }
}
