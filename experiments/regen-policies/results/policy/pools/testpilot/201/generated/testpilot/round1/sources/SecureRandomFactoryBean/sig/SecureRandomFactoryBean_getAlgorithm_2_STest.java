package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SecureRandomFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

public class SecureRandomFactoryBean_getAlgorithm_2_STest {

    @Test
    public void testGetAlgorithm() {
        // Create a new instance of the factory bean
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();

        // By default the algorithm should be null
        assertNull("Algorithm should be null before it is set", bean.getAlgorithm());

        // Set a specific algorithm and verify that the getter returns it
        String expectedAlgorithm = "SHA1PRNG";
        bean.setAlgorithm(expectedAlgorithm);
        assertEquals("Algorithm getter should return the value set via setter",
                     expectedAlgorithm, bean.getAlgorithm());
    }
}
