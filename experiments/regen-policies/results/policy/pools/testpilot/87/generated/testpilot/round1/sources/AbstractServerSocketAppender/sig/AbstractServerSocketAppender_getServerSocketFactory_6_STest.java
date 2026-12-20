package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.net.AbstractSocketAppender;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.net.ServerSocketFactory;

/**
 * Tests for {@link AbstractServerSocketAppender#getServerSocketFactory()}.
 */
public class AbstractServerSocketAppender_getServerSocketFactory_6_STest {

    /**
     * Concrete subclass that makes the protected {@code getServerSocketFactory()}
     * method visible for testing.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        @Override
        public String getRemoteHost() {
            return null; // not used in this test
        }

        @Override
        public int getPort() {
            return 0; // not used in this test
        }

        @Override
        public void start() {
            // no‑op for test
        }

        @Override
        public void stop() {
            // no‑op for test
        }

        /**
         * Exposes the protected method so the test can invoke it.
         */
        public ServerSocketFactory exposeGetServerSocketFactory() throws Exception {
            return super.getServerSocketFactory();
        }
    }

    @Test
    public void testGetServerSocketFactory() throws Exception {
        TestAppender appender = new TestAppender();

        // Invoke the method under test
        ServerSocketFactory factory = appender.exposeGetServerSocketFactory();

        // The factory must not be null
        assertNotNull("ServerSocketFactory should not be null", factory);

        // It should be the default factory provided by the JDK
        ServerSocketFactory defaultFactory = ServerSocketFactory.getDefault();
        assertThat(factory, Matchers.sameInstance(defaultFactory));

        // Additionally, verify the type
        assertThat(factory.getClass().getName(),
                Matchers.containsString("ServerSocketFactory"));
    }
}
