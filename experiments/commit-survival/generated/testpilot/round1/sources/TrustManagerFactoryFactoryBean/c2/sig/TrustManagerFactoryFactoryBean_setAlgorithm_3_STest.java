package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.TrustManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link TrustManagerFactoryFactoryBean#setAlgorithm(String)}.
 */
public class TrustManagerFactoryFactoryBean_setAlgorithm_3_STest {

    @Test
    public void testSetAlgorithm() {
        // Arrange: create the bean instance
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();

        // Pre‑condition: the algorithm should be null (or the default value) before setting
        assertNull("Algorithm should be null before being set", bean.getAlgorithm());

        // Act: set a custom algorithm name
        String expectedAlgorithm = "MyCustomAlgorithm";
        bean.setAlgorithm(expectedAlgorithm);

        // Assert: the getter should return the same value that was set
        assertThat("Algorithm should be set to the provided value", bean.getAlgorithm(),
                Matchers.is(expectedAlgorithm));
    }
}
