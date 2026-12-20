package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.TrustManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import javax.net.ssl.TrustManagerFactory;   // corrected import

public class TrustManagerFactoryFactoryBean_getAlgorithm_2_STest {

    @Test
    public void testGetAlgorithm() {
        // Create the bean with default configuration
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();

        // The default algorithm should match the JDK default for TrustManagerFactory
        String jdkDefault = TrustManagerFactory.getDefaultAlgorithm();
        assertEquals("Default algorithm should be the JDK default", jdkDefault, bean.getAlgorithm());

        // Set a custom algorithm and verify that the getter returns the new value
        String customAlg = "MyCustomAlgorithm";
        bean.setAlgorithm(customAlg);
        assertEquals("Getter should return the custom algorithm that was set", customAlg, bean.getAlgorithm());
    }
}
