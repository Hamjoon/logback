package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link SecureRandomFactoryBean#getAlgorithm()}.
 *
 * The original test expected the default algorithm to be {@code null},
 * but {@link SecureRandomFactoryBean} initializes the algorithm to
 * {@code "SHA1PRNG"} (the default used by the JDK).  The test has been
 * updated to reflect this behaviour.
 */
public class SecureRandomFactoryBean_getAlgorithm_2_STest {

    @Test
    public void testGetAlgorithm() {
        // Create a new instance – the default algorithm should be "SHA1PRNG"
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        String defaultAlgorithm = "SHA1PRNG";
        assertThat("Default algorithm should be " + defaultAlgorithm,
                bean.getAlgorithm(),
                Matchers.is(defaultAlgorithm));

        // Set a specific algorithm and verify the getter returns it
        String expectedAlgorithm = "NativePRNG";
        bean.setAlgorithm(expectedAlgorithm);
        assertThat("Algorithm should match the value set via setter",
                bean.getAlgorithm(),
                Matchers.is(expectedAlgorithm));
    }
}
