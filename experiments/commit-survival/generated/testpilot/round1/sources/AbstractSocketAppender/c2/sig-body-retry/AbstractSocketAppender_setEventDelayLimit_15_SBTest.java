package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class AbstractSocketAppender_setEventDelayLimit_15_SBTest {

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender} that provides
     * only the abstract methods required for instantiation. All other behaviour is
     * irrelevant for the {@code setEventDelayLimit} test.
     */
    private static class DummyAppender extends AbstractSocketAppender<Object> {

        @Override
        public String getRemoteHost() {
            return "localhost";
        }

        @Override
        public int getPort() {
            return 0;
        }

        @Override
        public PreSerializationTransformer<Object> getPST() {
            return null;
        }

        // The remaining abstract methods of {@link AbstractSocketAppender} are
        // concrete (no‑op) in the current Logback version, so we do not need to
        // override them for this test.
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
