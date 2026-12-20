package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.TrustManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import javax.net.ssl.TrustManagerFactory;

public class TrustManagerFactoryFactoryBean_getAlgorithm_2_SBDTest {

    @Test
    public void testGetAlgorithm() {
        // Arrange: create the bean with no algorithm configured
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();

        // Act & Assert: when no algorithm is set, the default algorithm should be returned
        String defaultAlgorithm = TrustManagerFactory.getDefaultAlgorithm();
        assertEquals("Expected default algorithm when none is configured", 
                     defaultAlgorithm, bean.getAlgorithm());

        // Arrange: set a custom algorithm
        String customAlgorithm = "CustomAlg";
        bean.setAlgorithm(customAlgorithm);

        // Act & Assert: the getter should now return the custom value
        assertEquals("Expected the custom algorithm after it has been set", 
                     customAlgorithm, bean.getAlgorithm());
    }
}
