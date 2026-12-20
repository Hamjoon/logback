package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;

import javax.net.ServerSocketFactory;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class AbstractServerSocketAppender_getServerSocketFactory_6_SBDTest {

    /**
     * Concrete subclass of {@link AbstractServerSocketAppender} that provides
     * the minimal implementations required for instantiation.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op for testing
        }

        @Override
        protected String getRemoteHost(Object eventObject) {
            return "localhost";
        }

        /**
         * The abstract method that the real {@code AbstractServerSocketAppender}
         * declares.  For the purpose of this test we can return any valid port
         * number – the value is never used by the method under test.
         */
        @Override
        protected int getPST() {
            return 0; // default port (unused in this test)
        }
    }

    @Test
    public void testGetServerSocketFactory() throws Exception {
        // Arrange: create a concrete instance of the abstract class
        TestAppender appender = new TestAppender();

        // Act: invoke the protected getServerSocketFactory() via reflection
        Method method = AbstractServerSocketAppender.class
                .getDeclaredMethod("getServerSocketFactory");
        method.setAccessible(true);
        ServerSocketFactory factory = (ServerSocketFactory) method.invoke(appender);

        // Assert: the returned factory should be the default one
        assertSame("Should return the default ServerSocketFactory",
                ServerSocketFactory.getDefault(), factory);
    }
}
