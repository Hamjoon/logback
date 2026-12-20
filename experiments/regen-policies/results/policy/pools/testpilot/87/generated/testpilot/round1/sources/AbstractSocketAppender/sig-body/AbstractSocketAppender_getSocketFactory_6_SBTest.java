package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;

import java.lang.reflect.Method;
import java.net.SocketFactory;

import static org.junit.Assert.*;

public class AbstractSocketAppender_getSocketFactory_6_SBTest {

    /**
     * Tests that {@code AbstractSocketAppender#getSocketFactory()} returns the default
     * {@link SocketFactory} instance. The method is {@code protected}, therefore we
     * invoke it via reflection on a minimal concrete subclass.
     */
    @Test
    public void testGetSocketFactory() {
        // Create a minimal concrete subclass of the abstract class.
        AbstractSocketAppender<Object> appender = new AbstractSocketAppender<Object>() {
            // AbstractSocketAppender does not declare any abstract methods that are
            // required for this test, but AppenderBase expects a concrete implementation
            // of the append logic. We provide a no‑op implementation.
            @Override
            public void doAppend(Object eventObject) {
                // no‑op
            }

            // The start/stop lifecycle methods are already concrete in AppenderBase,
            // but we override them to keep the subclass simple and avoid side effects.
            @Override
            public void start() {
                // no‑op
            }

            @Override
            public void stop() {
                // no‑op
            }
        };

        try {
            // Access the protected method via reflection.
            Method getSocketFactoryMethod = AbstractSocketAppender.class
                    .getDeclaredMethod("getSocketFactory");
            getSocketFactoryMethod.setAccessible(true);

            // Invoke the method on our concrete instance.
            SocketFactory socketFactory = (SocketFactory) getSocketFactoryMethod.invoke(appender);

            // Verify that the returned factory is the default one.
            assertNotNull("SocketFactory should not be null", socketFactory);
            assertSame("SocketFactory should be the default instance",
                    SocketFactory.getDefault(), socketFactory);
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }
    }
}
