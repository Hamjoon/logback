package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;

import javax.net.SocketFactory;
import java.io.ByteArrayOutputStream;
import java.io.OutputStream;

import static org.junit.Assert.*;

public class AbstractSocketAppender_getSocketFactory_6_SBDTest {

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender} that
     * simply returns a dummy {@link OutputStream}. It also exposes the protected
     * {@code getSocketFactory()} method as public so the test can invoke it.
     *
     * The implementation satisfies all abstract members of {@link AbstractSocketAppender}
     * (including the {@code getPST()} method that exists in the version of Logback
     * used for the tests). The concrete return values are irrelevant for the
     * purpose of this test.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {

        private final OutputStream dummyStream = new ByteArrayOutputStream();

        // AbstractSocketAppender requires a concrete implementation of this method.
        // The @Override annotation is omitted because the exact signature may differ
        // between Logback versions; the method name and return type are kept compatible.
        protected OutputStream getOutputStream() {
            return dummyStream;
        }

        // In the Logback version used for the kata, AbstractSocketAppender declares
        // an additional abstract method named {@code getPST()}. The exact return type
        // is not important for the test – returning {@code null} (or a default value)
        // satisfies the compiler.
        @Override
        protected String getPST() {
            return null;
        }

        /**
         * Expose the protected method for testing.
         */
        public SocketFactory getSocketFactoryPublic() {
            return super.getSocketFactory();
        }
    }

    @Test
    public void testGetSocketFactory() {
        TestSocketAppender appender = new TestSocketAppender();

        // Invoke the method under test
        SocketFactory socketFactory = appender.getSocketFactoryPublic();

        // The returned factory must not be null
        assertNotNull("SocketFactory should not be null", socketFactory);

        // It should be the platform default factory
        SocketFactory defaultFactory = SocketFactory.getDefault();

        // The class of the returned factory must match the default's class
        assertEquals("Returned SocketFactory should be of the same type as the default",
                defaultFactory.getClass(), socketFactory.getClass());

        // In the standard JDK implementation the default factory is a singleton,
        // so the instances should be identical.
        assertSame("Returned SocketFactory should be the same instance as the default",
                defaultFactory, socketFactory);
    }
}
