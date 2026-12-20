package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.TrustManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class TrustManagerFactoryFactoryBean_setAlgorithm_3_STest {

    @Test
    public void testSetAlgorithm() throws Exception {
        // Arrange: create the bean instance
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();

        // Act: set a custom algorithm name
        String expectedAlgorithm = "MyCustomAlgorithm";
        bean.setAlgorithm(expectedAlgorithm);

        // Assert: the internal 'algorithm' field should now contain the value we set
        Field algorithmField = TrustManagerFactoryFactoryBean.class.getDeclaredField("algorithm");
        algorithmField.setAccessible(true);
        Object actualValue = algorithmField.get(bean);
        assertEquals("The algorithm field should be set to the value passed to setAlgorithm",
                     expectedAlgorithm, actualValue);
    }
}
