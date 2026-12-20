package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyManagerFactoryFactoryBean_getAlgorithm_2_STest {

    @Test
    public void testGetAlgorithm() {
        // Create the bean instance
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();

        // By default the algorithm should be null (or whatever the implementation defines)
        // The test asserts that the default is null; if the implementation provides a
        // non‑null default, the assertion will fail, indicating a change in contract.
        assertNull("Default algorithm should be null", bean.getAlgorithm());

        // Set a custom algorithm and verify that the getter returns the same value
        String customAlgorithm = "MyCustomAlgorithm";
        bean.setAlgorithm(customAlgorithm);
        assertEquals("Getter should return the algorithm set via setter",
                     customAlgorithm, bean.getAlgorithm());
    }
}
