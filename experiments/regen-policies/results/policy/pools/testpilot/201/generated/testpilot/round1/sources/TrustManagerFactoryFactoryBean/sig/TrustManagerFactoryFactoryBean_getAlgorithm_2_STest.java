package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.TrustManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

public class TrustManagerFactoryFactoryBean_getAlgorithm_2_STest {

    @Test
    public void testGetAlgorithm() {
        // Create the bean instance
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();

        // By default the algorithm should be null (or whatever the default is)
        // We assert that it is null to verify the initial state.
        assertNull("Algorithm should be null before being set", bean.getAlgorithm());

        // Set a custom algorithm and verify that getAlgorithm returns it
        String customAlgorithm = "MyCustomAlgorithm";
        bean.setAlgorithm(customAlgorithm);
        assertEquals("Algorithm should match the value set via setAlgorithm",
                     customAlgorithm, bean.getAlgorithm());

        // Change the algorithm again to ensure the setter updates the value
        String anotherAlgorithm = "AnotherAlgorithm";
        bean.setAlgorithm(anotherAlgorithm);
        assertEquals("Algorithm should be updated to the new value",
                     anotherAlgorithm, bean.getAlgorithm());
    }
}
