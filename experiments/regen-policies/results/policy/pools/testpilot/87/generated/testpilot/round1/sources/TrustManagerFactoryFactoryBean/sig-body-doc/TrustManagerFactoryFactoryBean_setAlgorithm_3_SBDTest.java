package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.TrustManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link TrustManagerFactoryFactoryBean#setAlgorithm(String)}.
 */
public class TrustManagerFactoryFactoryBean_setAlgorithm_3_SBDTest {

    @Test
    public void testSetAlgorithm() throws Exception {
        // Arrange
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        String expectedAlgorithm = "MyTestAlgorithm";

        // Act
        bean.setAlgorithm(expectedAlgorithm);

        // Assert: verify that the private field 'algorithm' was set correctly
        Field algorithmField = TrustManagerFactoryFactoryBean.class.getDeclaredField("algorithm");
        algorithmField.setAccessible(true);
        Object actual = algorithmField.get(bean);
        assertEquals("The algorithm field should be set to the value passed to setAlgorithm",
                expectedAlgorithm, actual);
    }
}
