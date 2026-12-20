package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class AbstractSocketAppender_setEventDelayLimit_15_SBDTest {

    @Test
    public void testSetEventDelayLimit() throws Exception {
        // Arrange – a minimal concrete implementation of the abstract class
        MinimalAppender appender = new MinimalAppender();

        // Act – set a positive delay limit
        Duration positiveDelay = Duration.buildByMilliseconds(250);
        appender.setEventDelayLimit(positiveDelay);

        // Assert – the private field must contain the same Duration instance
        Field f = AbstractSocketAppender.class.getDeclaredField("eventDelayLimit");
        f.setAccessible(true);
        Duration stored = (Duration) f.get(appender);
        assertEquals("The stored eventDelayLimit should match the value set via the setter",
                positiveDelay, stored);

        // Act & Assert – setting a negative duration must be rejected
        try {
            appender.setEventDelayLimit(Duration.buildByMilliseconds(-5));
            fail("Expected IllegalArgumentException when a negative Duration is supplied");
        } catch (IllegalArgumentException ignored) {
            // expected behaviour
        }
    }

    /**
     * Minimal concrete subclass that satisfies the abstract contract of
     * {@link AbstractSocketAppender}. All networking‑related methods return dummy
     * values because the test only exercises the {@code setEventDelayLimit}
     * method.
     */
    private static class MinimalAppender extends AbstractSocketAppender<Object> {

        @Override
        protected String getRemoteHost() {
            return "localhost";
        }

        @Override
        protected int getPort() {
            return 0;
        }

        @Override
        protected String getRemoteAddress() {
            return null;
        }

        @Override
        protected int getRemotePort() {
            return 0;
        }

        @Override
        protected java.net.SocketAddress getRemoteSocketAddress() {
            return null;
        }

        @Override
        protected String getRemoteSocketAddressString() {
            return null;
        }

        @Override
        protected String getRemoteHostString() {
            return null;
        }

        @Override
        protected String getRemotePortString() {
            return null;
        }

        @Override
        protected String getRemoteAddressString() {
            return null;
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op – not needed for this test
        }

        @Override
        public void start() {
            // No‑op – not needed for this test
        }

        @Override
        public void stop() {
            // No‑op – not needed for this test
        }

        @Override
        public void setEncoder(ch.qos.logback.core.encoder.Encoder<Object> encoder) {
            // No‑op – not needed for this test
        }

        @Override
        public void setLayout(ch.qos.logback.core.LayoutBase<Object> layout) {
            // No‑op – not needed for this test
        }

        @Override
        public void setPreSerializationTransformer(PreSerializationTransformer<Object> pst) {
            // No‑op – not needed for this test
        }

        @Override
        public void setAppend(boolean flag) {
            // No‑op – not needed for this test
        }

        @Override
        public void setPrudent(boolean prudent) {
            // No‑op – not needed for this test
        }

        @Override
        public void setImmediateFlush(boolean immediateFlush) {
            // No‑op – not needed for this test
        }

        @Override
        public void setIncludeCallerData(boolean includeCallerData) {
            // No‑op – not needed for this test
        }

        @Override
        public void setContext(ch.qos.logback.core.Context context) {
            // No‑op – not needed for this test
        }

        @Override
        public void setName(String name) {
            // No‑op – not needed for this test
        }

        @Override
        public void setStarted(boolean started) {
            // No‑op – not needed for this test
        }

        @Override
        public void setParent(AppenderBase<Object> parent) {
            // No‑op – not needed for this test
        }

        @Override
        public void setExceptionHandler(ch.qos.logback.core.spi.AppenderAttachableImpl<Object> exceptionHandler) {
            // No‑op – not needed for this test
        }

        @Override
        public void setContextName(String contextName) {
            // No‑op – not needed for this test
        }

        @Override
        public void setContextListener(ch.qos.logback.core.spi.ContextAware contextAware) {
            // No‑op – not needed for this test
        }

        @Override
        public void setContextListenerList(java.util.List<ch.qos.logback.core.spi.ContextAware> listeners) {
            // No‑op – not needed for this test
        }

        @Override
        public void setContextNameList(java.util.List<String> names) {
            // No‑op – not needed for this test
        }

        @Override
        public void setContextList(java.util.List<ch.qos.logback.core.Context> contexts) {
            // No‑op – not needed for this test
        }

        @Override
        public void setContextMap(java.util.Map<String, ch.qos.logback.core.Context> map) {
            // No‑op – not needed for this test
        }

        @Override
        public void setContextMapList(java.util.List<java.util.Map<String, ch.qos.logback.core.Context>> list) {
            // No‑op – not needed for this test
        }
    }
}
