package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SecureRandomFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

public class SecureRandomFactoryBean_getAlgorithm_2_STest {

    @Test
    public void testGetAlgorithm() {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();

        // By default the algorithm should be null (no algorithm configured)
        assertNull("Algorithm should be null before any configuration", bean.getAlgorithm());

        // Configure an algorithm and verify the getter returns the same value
        String expectedAlgorithm = "SHA1PRNG";
        bean.setAlgorithm(expectedAlgorithm);
        assertEquals("Algorithm getter should return the value set via setter",
                     expectedAlgorithm, bean.getAlgorithm());
    }
}
