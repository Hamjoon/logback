package ch.qos.logback.core;

import ch.qos.logback.core.ConsoleAppender;
import ch.qos.logback.core.joran.spi.ConsoleTarget;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

import static org.junit.Assert.*;

public class ConsoleAppender_start_3_SBTest {

    /**
     * A concrete subclass that lets the test capture the stream passed to
     * {@link OutputStreamAppender#setOutputStream(OutputStream)} and also
     * overrides {@link ConsoleAppender#wrapWithJansi(OutputStream)} so we can
     * verify that the Jansi‑wrapping logic is exercised.
     */
    private static class TestAppender extends ConsoleAppender<Object> {
        private OutputStream captured;

        @Override
        public void setOutputStream(OutputStream os) {
            // remember the stream that the super‑class receives
            this.captured = os;
            super.setOutputStream(os);
        }

        @Override
        protected OutputStream wrapWithJansi(OutputStream os) {
            // when withJansi == true we expect this method to be called.
            // Return a *different* stream so we can detect the call.
            return new ByteArrayOutputStream();
        }

        public OutputStream getCaptured() {
            return captured;
        }
    }

    @Test
    public void testStart() throws Exception {
        // ---------- arrange ----------
        // mock a ConsoleTarget that returns a known stream
        ConsoleTarget mockTarget = Mockito.mock(ConsoleTarget.class);
        ByteArrayOutputStream targetStream = new ByteArrayOutputStream();
        Mockito.when(mockTarget.getStream()).thenReturn(targetStream);

        // create the test appender
        TestAppender appender = new TestAppender();

        // inject the mocked target
        Field targetField = ConsoleAppender.class.getDeclaredField("target");
        targetField.setAccessible(true);
        targetField.set(appender, mockTarget);

        // enable Jansi handling
        Field jansiField = ConsoleAppender.class.getDeclaredField("withJansi");
        jansiField.setAccessible(true);
        jansiField.setBoolean(appender, true);

        // ---------- act ----------
        appender.start();

        // ---------- assert ----------
        // 1. The stream set on the appender must be the one returned by wrapWithJansi,
        //    i.e. it must NOT be the original targetStream.
        OutputStream captured = appender.getCaptured();
        assertNotNull("OutputStream should have been captured", captured);
        assertNotSame("When withJansi is true the stream must be wrapped", targetStream, captured);
        assertTrue("Wrapped stream should be a ByteArrayOutputStream", captured instanceof ByteArrayOutputStream);

        // 2. The appender should have added the three informational messages.
        //    Retrieve the StatusManager via reflection (it is defined in the superclass).
        Field smField = ConsoleAppender.class.getSuperclass().getDeclaredField("statusManager");
        smField.setAccessible(true);
        StatusManager sm = (StatusManager) smField.get(appender);
        List<Status> statusList = sm.getCopyOfStatusList();

        // there must be at least three INFO messages containing the expected text
        long infoCount = statusList.stream()
                .filter(s -> s.getLevel() == Status.INFO)
                .filter(s -> s.getMessage() != null && s.getMessage().contains("NOTE: Writing to the console"))
                .count();

        assertTrue("Expected at least three INFO status messages about console writing", infoCount >= 3);
    }
}
