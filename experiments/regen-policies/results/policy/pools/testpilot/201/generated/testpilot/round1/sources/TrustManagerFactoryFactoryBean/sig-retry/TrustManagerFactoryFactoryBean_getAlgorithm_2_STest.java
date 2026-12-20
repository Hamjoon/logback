package ch.qos.logback.core.net.ssl;

import org.junit.Test;

import javax.net.ssl.TrustManagerFactory;

import static org.junit.Assert.*;

public class TrustManagerFactoryFactoryBean_getAlgorithm_2_STest {

    @Test
    public void testGetAlgorithm() {
        // Create the bean instance
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();

        // By default the algorithm should be the JVM default (usually "PKIX")
        String defaultAlgorithm = TrustManagerFactory.getDefaultAlgorithm();
        assertEquals("Algorithm should be the default JVM algorithm before being set",
                     defaultAlgorithm, bean.getAlgorithm());

        // Set a custom algorithm and verify that getAlgorithm returns it
        String customAlgorithm = "MyCustomAlgorithm";
        bean.setAlgorithm(customAlgorithm);
        assertEquals("Algorithm should match the value set via setAlgorithm",
                     customAlgorithm, bean.getAlgorithm());

        // Change the algorithm again to ensure the setter updates the value
        String anotherAlgorithm = "AnotherAlgorithm";
        bean.setAlgorithm(anotherAlgorithm);
        assertEquals("Algorithm should be updated to the new value",
                     anotherAlgorithm, bean.getAlgorithm());
    }
}
