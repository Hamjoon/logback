package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class AbstractSocketAppender_setEventDelayLimit_15_SBTest {

    /**
     * A minimal concrete implementation of {@link AbstractSocketAppender} so that we can
     * instantiate it and invoke {@code setEventDelayLimit}. The abstract methods are
     * implemented as no‑ops because they are irrelevant for this test.
     */
    private static class DummyAppender extends AbstractSocketAppender<Object> {
        @Override
        protected void append(Object eventObject) {
            // no‑op
        }

        @Override
        public void start() {
            // no‑op
        }

        @Override
        public void stop() {
            // no‑op
        }

        @Override
        public String getRemoteHost() {
            return "localhost";
        }

        @Override
        public int getPort() {
            return 0;
        }

        @Override
        public void setRemoteHost(String remoteHost) {
            // no‑op
        }

        @Override
        public void setPort(int port) {
            // no‑op
        }

        @Override
        public void setEncoder(ch.qos.logback.core.encoder.Encoder<Object> encoder) {
            // no‑op
        }

        @Override
        public void setLayout(ch.qos.logback.core.Layout<Object> layout) {
            // no‑op
        }

        @Override
        public void setPreSerializationTransformer(PreSerializationTransformer<Object> pst) {
            // no‑op
        }

        @Override
        public void setIncludeCallerData(boolean includeCallerData) {
            // no‑op
        }

        @Override
        public void setContext(ch.qos.logback.core.Context context) {
            // no‑op
        }

        @Override
        public void setName(String name) {
            // no‑op
        }

        @Override
        public void setAppenderBase(AppenderBase<Object> appenderBase) {
            // no‑op
        }
    }

    @Test
    public void testSetEventDelayLimit() throws Exception {
        DummyAppender appender = new DummyAppender();

        // 1. Set a non‑null Duration and verify the private field is updated.
        Duration d1 = Duration.buildByMilliseconds(1234);
        appender.setEventDelayLimit(d1);

        Field field = AbstractSocketAppender.class.getDeclaredField("eventDelayLimit");
        field.setAccessible(true);
        Object value = field.get(appender);
        assertSame("The eventDelayLimit field should reference the Duration instance that was set", d1, value);

        // 2. Set null and verify the field becomes null.
        appender.setEventDelayLimit(null);
        assertNull("The eventDelayLimit field should be null after setting null", field.get(appender));
    }
}
