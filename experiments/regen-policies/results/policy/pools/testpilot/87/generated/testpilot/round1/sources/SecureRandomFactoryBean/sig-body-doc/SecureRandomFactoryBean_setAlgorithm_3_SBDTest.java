package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SecureRandomFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SecureRandomFactoryBean#setAlgorithm(String)}.
 */
public class SecureRandomFactoryBean_setAlgorithm_3_SBDTest {

    @Test
    public void testSetAlgorithm() throws Exception {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();

        // 1. Set a valid algorithm name and verify the private field is updated.
        String algo1 = "SHA1PRNG";
        bean.setAlgorithm(algo1);
        Field algorithmField = SecureRandomFactoryBean.class.getDeclaredField("algorithm");
        algorithmField.setAccessible(true);
        Object storedAlgo1 = algorithmField.get(bean);
        assertEquals("Algorithm field should contain the value set via setAlgorithm()", algo1, storedAlgo1);

        // 2. Set a different algorithm name (including a null) and verify the change.
        String algo2 = "NativePRNG";
        bean.setAlgorithm(algo2);
        Object storedAlgo2 = algorithmField.get(bean);
        assertEquals("Algorithm field should be updated to the new value", algo2, storedAlgo2);

        // 3. Setting null should result in a null field (the bean does not validate here).
        bean.setAlgorithm(null);
        Object storedAlgo3 = algorithmField.get(bean);
        assertNull("Algorithm field should be null after setting null", storedAlgo3);
    }
}
