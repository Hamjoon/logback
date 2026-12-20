package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.TrustManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class TrustManagerFactoryFactoryBean_setAlgorithm_3_SBTest {

    @Test
    public void testSetAlgorithm() throws Exception {
        // Arrange
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        String expectedAlgorithm = "PKIX";

        // Act
        bean.setAlgorithm(expectedAlgorithm);

        // Assert – use reflection to verify the private field was set
        Field algorithmField = TrustManagerFactoryFactoryBean.class.getDeclaredField("algorithm");
        algorithmField.setAccessible(true);
        Object actualValue = algorithmField.get(bean);
        assertEquals("The algorithm field should be set to the value passed to setAlgorithm()", 
                     expectedAlgorithm, actualValue);
    }
}
