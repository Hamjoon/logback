package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import javax.net.ssl.KeyManagerFactory;   // corrected import

public class KeyManagerFactoryFactoryBean_getAlgorithm_2_SBTest {

    @Test
    public void testGetAlgorithm() throws Exception {
        // Create the bean instance
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();

        // 1. When no algorithm is set, it should return the JDK default algorithm
        String defaultAlg = KeyManagerFactory.getDefaultAlgorithm();
        assertEquals("Algorithm should default to KeyManagerFactory's default",
                     defaultAlg, bean.getAlgorithm());

        // 2. Set a custom algorithm via reflection (in case there is no public setter)
        String customAlg = "MyCustomAlgorithm";
        Field algField = KeyManagerFactoryFactoryBean.class.getDeclaredField("algorithm");
        algField.setAccessible(true);
        algField.set(bean, customAlg);

        // Verify that the custom algorithm is returned
        assertEquals("Algorithm should return the value set on the bean",
                     customAlg, bean.getAlgorithm());
    }
}
