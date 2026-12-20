package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SecureRandomFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class SecureRandomFactoryBean_getAlgorithm_2_STest {

    @Test
    public void testGetAlgorithm() {
        // Create a new instance – the default algorithm should be null
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        assertThat("Default algorithm should be null", bean.getAlgorithm(), Matchers.nullValue());

        // Set a specific algorithm and verify the getter returns it
        String expectedAlgorithm = "SHA1PRNG";
        bean.setAlgorithm(expectedAlgorithm);
        assertThat("Algorithm should match the value set via setter", bean.getAlgorithm(),
                Matchers.is(expectedAlgorithm));
    }
}
