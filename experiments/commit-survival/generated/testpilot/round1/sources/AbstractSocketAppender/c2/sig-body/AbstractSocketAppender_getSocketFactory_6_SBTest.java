package ch.qos.logback.core.net;

import java.net.SocketFactory;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractSocketAppender_getSocketFactory_6_SBTest {

    /**
     * Concrete subclass that simply exposes the protected {@code getSocketFactory()}
     * method for testing.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {
        @Override
        protected String getRemoteHost() {
            // Not used in this test
            return "localhost";
        }

        @Override
        protected int getPort() {
            // Not used in this test
            return 0;
        }

        /**
         * Public wrapper that delegates to the protected method in the superclass.
         */
        public SocketFactory exposeGetSocketFactory() {
            return super.getSocketFactory();
        }
    }

    @Test
    public void testGetSocketFactory() {
        TestSocketAppender appender = new TestSocketAppender();
        SocketFactory factoryFromAppender = appender.exposeGetSocketFactory();
        SocketFactory defaultFactory = SocketFactory.getDefault();

        assertNotNull("SocketFactory should not be null", factoryFromAppender);
        assertSame("AbstractSocketAppender#getSocketFactory() must return the default SocketFactory",
                defaultFactory, factoryFromAppender);
    }
}
