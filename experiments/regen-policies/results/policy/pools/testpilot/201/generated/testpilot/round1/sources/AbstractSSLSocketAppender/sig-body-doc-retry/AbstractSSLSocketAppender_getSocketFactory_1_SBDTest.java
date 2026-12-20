package ch.qos.logback.core.net;

import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import javax.net.SocketFactory;

import static org.junit.Assert.*;

public class AbstractSSLSocketAppender_getSocketFactory_1_SBDTest {

    /**
     * Minimal concrete implementation of {@link AbstractSSLSocketAppender}
     * required for instantiating the abstract class.
     */
    private static class TestAppender extends AbstractSSLSocketAppender<Object> {

        @Override
        public String getRemoteHost() {
            return "localhost";
        }

        @Override
        public int getPort() {
            return 0;
        }

        // AbstractSocketAppender defines this abstract method; a simple stub is sufficient for the test.
        @Override
        public String getPST() {
            return null;
        }
    }

    @Test
    public void testGetSocketFactory() throws Exception {
        // Arrange: create a concrete appender and a mock socket factory
        TestAppender appender = new TestAppender();
        ConfigurableSSLSocketFactory mockFactory = Mockito.mock(ConfigurableSSLSocketFactory.class);

        // Use reflection to inject the mock into the protected field 'socketFactory'
        Field socketFactoryField = AbstractSSLSocketAppender.class.getDeclaredField("socketFactory");
        socketFactoryField.setAccessible(true);
        socketFactoryField.set(appender, mockFactory);

        // Act: invoke the protected getSocketFactory() (accessible because we are in the same package)
        SocketFactory returnedFactory = appender.getSocketFactory();

        // Assert: the returned instance is exactly the one we injected
        assertSame("getSocketFactory should return the injected socketFactory", mockFactory, returnedFactory);
        assertTrue("Returned factory should be an instance of ConfigurableSSLSocketFactory",
                returnedFactory instanceof ConfigurableSSLSocketFactory);
    }
}
