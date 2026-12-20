package ch.qos.logback.core.net;

import ch.qos.logback.core.spi.PostProcessor;
import org.junit.Test;
import org.mockito.Mockito;

import javax.net.SocketFactory;
import java.lang.reflect.Field;

import static org.junit.Assert.assertSame;

/**
 * Test that {@link AbstractSSLSocketAppender#getSocketFactory()} returns the
 * {@link SocketFactory} that was set on the appender.
 */
public class AbstractSSLSocketAppender_getSocketFactory_1_SBTest {

    @Test
    public void testGetSocketFactory() throws Exception {
        // Arrange: create a mock SocketFactory and a concrete instance of the abstract class
        SocketFactory mockFactory = Mockito.mock(SocketFactory.class);
        AbstractSSLSocketAppender<Object> appender = new AbstractSSLSocketAppender<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op – we are only interested in the socketFactory handling
            }

            @Override
            protected PostProcessor<Object> getPST() {
                // The abstract method required by AbstractSocketAppender; not needed for this test
                return null;
            }
        };

        // Act: inject the mock factory into the private field using reflection
        Field socketFactoryField = AbstractSSLSocketAppender.class.getDeclaredField("socketFactory");
        socketFactoryField.setAccessible(true);
        socketFactoryField.set(appender, mockFactory);

        // Retrieve the factory via the public getter
        SocketFactory result = appender.getSocketFactory();

        // Assert: the getter should return the exact instance we injected
        assertSame("Returned SocketFactory should be the one set", mockFactory, result);
    }
}
