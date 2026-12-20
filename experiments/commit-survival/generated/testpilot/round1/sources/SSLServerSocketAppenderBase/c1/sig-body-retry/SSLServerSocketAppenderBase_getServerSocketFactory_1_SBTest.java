package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.ssl.ConfigurableSSLServerSocketFactory;
import ch.qos.logback.core.net.ssl.SSLComponent;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import javax.net.ServerSocketFactory;

import static org.junit.Assert.*;

public class SSLServerSocketAppenderBase_getServerSocketFactory_1_SBTest {

    @Test
    public void testGetServerSocketFactory() throws Exception {
        // Create a real‑method mock of the abstract class
        SSLServerSocketAppenderBase<?> appender =
                Mockito.mock(SSLServerSocketAppenderBase.class, Mockito.CALLS_REAL_METHODS);

        // Prepare a dummy ServerSocketFactory
        ServerSocketFactory dummyFactory = Mockito.mock(ServerSocketFactory.class);

        // Inject the dummy factory into the protected field 'socketFactory'
        Field socketFactoryField = SSLServerSocketAppenderBase.class.getDeclaredField("socketFactory");
        socketFactoryField.setAccessible(true);
        socketFactoryField.set(appender, dummyFactory);

        // Invoke the protected method getServerSocketFactory()
        Method getFactoryMethod = SSLServerSocketAppenderBase.class
                .getDeclaredMethod("getServerSocketFactory");
        getFactoryMethod.setAccessible(true);
        Object returnedFactory = getFactoryMethod.invoke(appender);

        // Verify that the returned factory is the same instance we injected
        assertSame("The returned ServerSocketFactory should be the one set in the field",
                dummyFactory, returnedFactory);
    }
}
