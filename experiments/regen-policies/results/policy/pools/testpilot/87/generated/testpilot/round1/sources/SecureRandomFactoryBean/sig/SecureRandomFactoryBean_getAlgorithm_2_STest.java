package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SecureRandomFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class SecureRandomFactoryBean_getAlgorithm_2_STest {

    @Test
    public void testGetAlgorithm() {
        // Create the bean under test
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();

        // 1. By default the algorithm should be null (no value has been set)
        assertNull("Algorithm should be null before any setter call", bean.getAlgorithm());

        // 2. After setting an algorithm, the getter must return the same value
        String firstAlgo = "SHA1PRNG";
        bean.setAlgorithm(firstAlgo);
        assertEquals("Getter should return the algorithm that was set", firstAlgo, bean.getAlgorithm());

        // 3. Changing the algorithm should be reflected by the getter as well
        String secondAlgo = "NativePRNG";
        bean.setAlgorithm(secondAlgo);
        assertThat("Getter should reflect the most recent algorithm value", bean.getAlgorithm(),
                Matchers.is(secondAlgo));
    }
}
