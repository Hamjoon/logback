package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.net.ssl.KeyManagerFactoryFactoryBean;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SSLContextFactoryBean_getKeyManagerFactory_8_SBDTest {

    @Test
    public void testGetKeyManagerFactory() throws Exception {
        // Create the bean under test
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // --------------------------------------------------------------------
        // 1. Default behaviour – no keyManagerFactory has been set.
        // --------------------------------------------------------------------
        KeyManagerFactoryFactoryBean defaultFactory1 = bean.getKeyManagerFactory();
        assertNotNull("Default factory should never be null", defaultFactory1);

        // The implementation creates a *new* instance each time when the
        // internal field is null, therefore two successive calls must return
        // distinct objects.
        KeyManagerFactoryFactoryBean defaultFactory2 = bean.getKeyManagerFactory();
        assertNotSame("Two calls with no explicit configuration should return different instances",
                defaultFactory1, defaultFactory2);

        // --------------------------------------------------------------------
        // 2. Explicit configuration – a custom factory is supplied.
        // --------------------------------------------------------------------
        // Create a mock (or a real) KeyManagerFactoryFactoryBean to inject.
        KeyManagerFactoryFactoryBean customFactory = Mockito.mock(KeyManagerFactoryFactoryBean.class);

        // The SSLContextFactoryBean does not expose a public setter for the
        // keyManagerFactory field, so we set it via reflection.
        Field kmfField = SSLContextFactoryBean.class.getDeclaredField("keyManagerFactory");
        kmfField.setAccessible(true);
        kmfField.set(bean, customFactory);

        // Now the getter must return the exact instance we injected.
        KeyManagerFactoryFactoryBean returnedFactory = bean.getKeyManagerFactory();
        assertSame("When a custom factory is set, getKeyManagerFactory should return that instance",
                customFactory, returnedFactory);
    }
}
