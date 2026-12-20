package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.net.AbstractSocketAppender;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.Test;
import static org.junit.Assert.*;
import javax.net.ServerSocketFactory;

/**
 * Tests for {@link AbstractServerSocketAppender#getServerSocketFactory()}.
 */
public class AbstractServerSocketAppender_getServerSocketFactory_6_SBTest {

    /**
     * Minimal concrete implementation of {@link AbstractServerSocketAppender}
     * that exposes the protected {@code getServerSocketFactory()} method as public.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        // expose the protected method for testing
        public ServerSocketFactory publicGetServerSocketFactory() throws Exception {
            return super.getServerSocketFactory();
        }

        // -----------------------------------------------------------------
        // Abstract methods required by AbstractServerSocketAppender.
        // The implementations are trivial because the test does not depend
        // on their behaviour.
        // -----------------------------------------------------------------
        @Override
        protected String getRemoteHost() {
            return null;
        }

        @Override
        protected int getPort() {
            return 0;
        }

        @Override
        protected java.net.InetAddress getRemoteAddress() {
            return null;
        }

        @Override
        protected void start() {
            // no‑op
        }

        @Override
        protected void stop() {
            // no‑op
        }

        @Override
        protected void append(Object eventObject) {
            // no‑op
        }

        @Override
        protected PreSerializationTransformer<Object> getEncoder() {
            return null;
        }

        @Override
        public String getName() {
            return "TestAppender";
        }

        @Override
        public void setContext(ch.qos.logback.core.Context context) {
            // no‑op
        }

        @Override
        public ch.qos.logback.core.Context getContext() {
            return null;
        }

        @Override
        public void addStatus(ch.qos.logback.core.status.Status status) {
            // no‑op
        }

        @Override
        public void addInfo(String msg) {
            // no‑op
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
            // no‑op
        }

        @Override
        public void addWarn(String msg) {
            // no‑op
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            // no‑op
        }

        @Override
        public void addError(String msg) {
            // no‑op
        }

        @Override
        public void addError(String msg, Throwable ex) {
            // no‑op
        }

        @Override
        public boolean isStarted() {
            return false;
        }

        @Override
        public void startIfNecessary() {
            // no‑op
        }

        @Override
        public void stopIfNecessary() {
            // no‑op
        }

        @Override
        public void setName(String name) {
            // no‑op
        }

        @Override
        public void setContextName(String contextName) {
            // no‑op
        }

        @Override
        public void setContext(ch.qos.logback.core.Context context) {
            // no‑op
        }

        @Override
        public void setLayout(ch.qos.logback.core.Layout<Object> layout) {
            // no‑op
        }

        @Override
        public ch.qos.logback.core.Layout<Object> getLayout() {
            return null;
        }

        @Override
        public void setEncoder(ch.qos.logback.core.encoder.Encoder<Object> encoder) {
            // no‑op
        }

        @Override
        public ch.qos.logback.core.encoder.Encoder<Object> getEncoder() {
            return null;
        }

        @Override
        public void setFilter(ch.qos.logback.core.filter.Filter<Object> filter) {
            // no‑op
        }

        @Override
        public java.util.List<ch.qos.logback.core.filter.Filter<Object>> getCopyOfAttachedFiltersList() {
            return null;
        }

        @Override
        public void addFilter(ch.qos.logback.core.filter.Filter<Object> newFilter) {
            // no‑op
        }

        @Override
        public void clearAllFilters() {
            // no‑op
        }
    }

    @Test
    public void testGetServerSocketFactory() throws Exception {
        TestAppender appender = new TestAppender();

        ServerSocketFactory factory = appender.publicGetServerSocketFactory();

        assertNotNull("Factory should not be null", factory);
        assertSame("Factory should be the default ServerSocketFactory",
                ServerSocketFactory.getDefault(),
                factory);
    }
}
