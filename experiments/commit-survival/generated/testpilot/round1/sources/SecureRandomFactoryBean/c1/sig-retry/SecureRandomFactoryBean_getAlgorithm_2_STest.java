package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

public class SecureRandomFactoryBean_getAlgorithm_2_STest {

    @Test
    public void testGetAlgorithm() {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();

        // The factory bean defines a default algorithm (currently "SHA1PRNG").
        // Verify that the default is as expected.
        String defaultAlgorithm = bean.getAlgorithm();
        assertNotNull("Algorithm should have a default value", defaultAlgorithm);
        assertEquals("Default algorithm should be SHA1PRNG", "SHA1PRNG", defaultAlgorithm);

        // Configure a different algorithm and verify the getter returns the new value.
        String expectedAlgorithm = "NativePRNG";
        bean.setAlgorithm(expectedAlgorithm);
        assertEquals("Algorithm getter should return the value set via setter",
                     expectedAlgorithm, bean.getAlgorithm());
    }
}
