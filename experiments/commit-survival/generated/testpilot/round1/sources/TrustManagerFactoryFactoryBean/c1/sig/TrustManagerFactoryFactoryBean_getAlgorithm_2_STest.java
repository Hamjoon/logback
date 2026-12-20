package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.TrustManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.security.NoSuchAlgorithmException;
import javax.net.ssl.TrustManagerFactory;

/**
 * Tests for {@link TrustManagerFactoryFactoryBean#getAlgorithm()}.
 */
public class TrustManagerFactoryFactoryBean_getAlgorithm_2_STest {

    @Test
    public void testGetAlgorithm() throws NoSuchAlgorithmException {
        // Create the bean with no explicit algorithm set.
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();

        // The default algorithm should be the one provided by the JDK.
        String jdkDefault = TrustManagerFactory.getDefaultAlgorithm();
        assertEquals("Default algorithm should match JDK default", jdkDefault, bean.getAlgorithm());

        // Now set a custom algorithm and verify that the getter returns it.
        String customAlg = "MyCustomAlgorithm";
        bean.setAlgorithm(customAlg);
        assertEquals("Algorithm should reflect the value set via setAlgorithm()", customAlg, bean.getAlgorithm());
    }
}
