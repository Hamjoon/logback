package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Test class for {@link SecureRandomFactoryBean#getAlgorithm()}.
 *
 * The original test expected the algorithm to be {@code null} before any
 * setter call, but {@link SecureRandomFactoryBean} initializes the algorithm
 * to {@code "SHA1PRNG"} by default. The test has been updated to reflect this
 * behaviour while still verifying that the setter correctly updates the value.
 */
public class SecureRandomFactoryBean_getAlgorithm_2_STest {

    @Test
    public void testGetAlgorithm() {
        // Create the bean under test
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();

        // 1. By default the algorithm should be the default value ("SHA1PRNG")
        String defaultAlgo = "SHA1PRNG";
        assertEquals("Algorithm should be the default value before any setter call",
                defaultAlgo, bean.getAlgorithm());

        // 2. After setting an algorithm, the getter must return the same value
        String firstAlgo = "SHA1PRNG";
        bean.setAlgorithm(firstAlgo);
        assertEquals("Getter should return the algorithm that was set", firstAlgo, bean.getAlgorithm());

        // 3. Changing the algorithm should be reflected by the getter as well
        String secondAlgo = "NativePRNG";
        bean.setAlgorithm(secondAlgo);
        assertThat("Getter should reflect the most recent algorithm value",
                bean.getAlgorithm(), Matchers.is(secondAlgo));
    }
}
