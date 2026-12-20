package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import java.security.TrustManagerFactory;
import static org.junit.Assert.*;

public class TrustManagerFactoryFactoryBean_getAlgorithm_2_STest {

    @Test
    public void testGetAlgorithm() {
        // Create the bean under test
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();

        // The default algorithm is defined by the JDK (usually "PKIX")
        String defaultAlgorithm = TrustManagerFactory.getDefaultAlgorithm();

        // Verify that the bean returns the JDK default algorithm before any configuration
        assertEquals("Algorithm should be the JDK default before any configuration",
                defaultAlgorithm, bean.getAlgorithm());

        // Define a custom algorithm name
        String customAlgorithm = "MyCustomAlg";

        // Set the algorithm using the bean's setter
        bean.setAlgorithm(customAlgorithm);

        // Verify that the getter returns the value that was set
        assertEquals("Getter should return the algorithm that was set",
                customAlgorithm, bean.getAlgorithm());
    }
}
