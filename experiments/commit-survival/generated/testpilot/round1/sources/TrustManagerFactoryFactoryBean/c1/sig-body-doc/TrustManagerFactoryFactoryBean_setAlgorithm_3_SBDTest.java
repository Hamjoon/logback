package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Test class for {@link TrustManagerFactoryFactoryBean#setAlgorithm(String)}.
 */
public class TrustManagerFactoryFactoryBean_setAlgorithm_3_SBDTest {

    @Test
    public void testSetAlgorithm() throws Exception {
        // Arrange: create the bean instance
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();

        // Act: set a custom algorithm name
        String expectedAlgorithm = "MyCustomAlgorithm";
        bean.setAlgorithm(expectedAlgorithm);

        // Assert: the private 'algorithm' field should contain the value we set
        Field algorithmField = TrustManagerFactoryFactoryBean.class.getDeclaredField("algorithm");
        algorithmField.setAccessible(true);
        Object actualValue = algorithmField.get(bean);
        assertEquals("The algorithm field should be set to the provided value",
                     expectedAlgorithm, actualValue);
    }
}
