package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SecureRandomFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SecureRandomFactoryBean#setAlgorithm(String)}.
 */
public class SecureRandomFactoryBean_setAlgorithm_3_SDTest {

    @Test
    public void testSetAlgorithm() throws Exception {
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();

        // 1. Set a concrete algorithm and verify the internal state via reflection.
        String algo = "SHA1PRNG";
        bean.setAlgorithm(algo);

        Field algorithmField = SecureRandomFactoryBean.class.getDeclaredField("algorithm");
        algorithmField.setAccessible(true);
        Object storedAlgo = algorithmField.get(bean);
        assertEquals("Algorithm should be stored exactly as supplied", algo, storedAlgo);

        // 2. Set the algorithm to null and verify that the internal field is cleared.
        bean.setAlgorithm(null);
        Object clearedAlgo = algorithmField.get(bean);
        assertNull("Algorithm field should be null after setting null", clearedAlgo);
    }
}
