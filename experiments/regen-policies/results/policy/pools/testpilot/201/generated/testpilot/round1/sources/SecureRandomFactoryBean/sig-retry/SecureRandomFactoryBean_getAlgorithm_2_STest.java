package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

public class SecureRandomFactoryBean_getAlgorithm_2_STest {

    @Test
    public void testGetAlgorithm() {
        // Create a new instance of the factory bean
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();

        // The bean supplies a default algorithm (Logback uses "SHA1PRNG" if none is set)
        String defaultAlgorithm = bean.getAlgorithm();
        assertNotNull("Algorithm should have a default value", defaultAlgorithm);
        // Optional – verify the known default value used by Logback
        assertEquals("Default algorithm should be SHA1PRNG", "SHA1PRNG", defaultAlgorithm);

        // Set a specific algorithm and verify that the getter returns it
        String expectedAlgorithm = "NativePRNG";
        bean.setAlgorithm(expectedAlgorithm);
        assertEquals("Algorithm getter should return the value set via setter",
                     expectedAlgorithm, bean.getAlgorithm());
    }
}
