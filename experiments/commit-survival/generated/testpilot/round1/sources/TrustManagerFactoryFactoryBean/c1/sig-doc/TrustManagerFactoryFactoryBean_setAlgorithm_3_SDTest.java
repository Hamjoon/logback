package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.TrustManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.security.NoSuchAlgorithmException;
import javax.net.ssl.TrustManagerFactory;

/**
 * Tests for {@link TrustManagerFactoryFactoryBean#setAlgorithm(String)}.
 */
public class TrustManagerFactoryFactoryBean_setAlgorithm_3_SDTest {

    @Test
    public void testSetAlgorithm() throws Exception {
        // Arrange: create the factory bean and choose a known algorithm.
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        String expectedAlgorithm = "PKIX";

        // Act: set the algorithm and initialise the bean.
        bean.setAlgorithm(expectedAlgorithm);
        bean.afterPropertiesSet(); // triggers creation of the TrustManagerFactory

        // Assert: the produced TrustManagerFactory must use the algorithm we set.
        TrustManagerFactory tmf = bean.getObject();
        assertNotNull("TrustManagerFactory should not be null after initialization", tmf);
        assertEquals("Algorithm set via setAlgorithm should be reflected in the created TrustManagerFactory",
                     expectedAlgorithm, tmf.getAlgorithm());
    }
}
