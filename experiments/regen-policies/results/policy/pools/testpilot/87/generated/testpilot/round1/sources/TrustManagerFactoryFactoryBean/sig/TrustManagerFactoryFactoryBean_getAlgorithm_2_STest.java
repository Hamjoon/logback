package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.TrustManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

public class TrustManagerFactoryFactoryBean_getAlgorithm_2_STest {

    @Test
    public void testGetAlgorithm() {
        // Create the bean under test
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();

        // By default the algorithm should be null (or whatever the implementation defines)
        // The test asserts the default state is null – adjust if the implementation uses a different default.
        assertNull("Algorithm should be null before any configuration", bean.getAlgorithm());

        // Define a sample algorithm name
        String expectedAlgorithm = "PKIX";

        // Set the algorithm using the bean's setter (if available)
        bean.setAlgorithm(expectedAlgorithm);

        // Verify that the getter returns the value that was set
        assertEquals("Getter should return the algorithm that was set", expectedAlgorithm, bean.getAlgorithm());
    }
}
