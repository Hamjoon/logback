package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyManagerFactoryFactoryBean_getAlgorithm_2_STest {

    @Test
    public void testGetAlgorithm() {
        // Create the bean instance
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();

        // The default algorithm provided by the implementation is "SunX509".
        // Verify that the getter returns this default value.
        String defaultAlgorithm = bean.getAlgorithm();
        assertNotNull("Default algorithm should not be null", defaultAlgorithm);
        assertEquals("Default algorithm should be SunX509", "SunX509", defaultAlgorithm);

        // Set a custom algorithm and verify that the getter returns the same value
        String customAlgorithm = "MyCustomAlgorithm";
        bean.setAlgorithm(customAlgorithm);
        assertEquals("Getter should return the algorithm set via setter",
                     customAlgorithm, bean.getAlgorithm());
    }
}
