package ch.qos.logback.core.status;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class StatusUtil_noXMLParsingErrorsOccurred_8_SBTest {

    /**
     * Helper that uses reflection to set the {@code timestamp} field of a {@link Status}
     * (the field is package‑private in Logback's {@code StatusBase} implementation).
     */
    private static void setTimestamp(Status status, long ts) {
        try {
            Field f = status.getClass().getSuperclass().getDeclaredField("timestamp");
            f.setAccessible(true);
            f.setLong(status, ts);
        } catch (Exception e) {
            throw new RuntimeException("Unable to set timestamp via reflection", e);
        }
    }

    @Test
    public void testNoXMLParsingErrorsOccurred() {
        // Arrange: create a context – it owns a StatusManager where we will register statuses
        ContextBase context = new ContextBase();

        // Timestamps for the test
        long now = System.currentTimeMillis();
        long past = now - 1_000L;   // 1 second before now
        long future = now + 1_000L; // 1 second after now

        // 1) Add a non‑XML error that occurred before the threshold
        ErrorStatus nonXmlError = new ErrorStatus("Non‑XML error", new Object());
        setTimestamp(nonXmlError, past);
        context.getStatusManager().add(nonXmlError);

        // 2) Add an XML parsing error that occurs after the threshold
        ErrorStatus xmlErrorAfter = new ErrorStatus("XML parsing error", new Object());
        setTimestamp(xmlErrorAfter, future);
        context.getStatusManager().add(xmlErrorAfter);

        // Act & Assert: with a threshold of 'now' we expect a parsing error to be reported
        assertFalse("Expected XML parsing errors after the threshold",
                StatusUtil.noXMLParsingErrorsOccurred(context, now));

        // 3) Add an older XML parsing error (should be ignored by the threshold)
        ErrorStatus xmlErrorBefore = new ErrorStatus("XML parsing error (old)", new Object());
        setTimestamp(xmlErrorBefore, past);
        context.getStatusManager().add(xmlErrorBefore);

        // Act & Assert: with a threshold beyond all recorded timestamps, no XML errors should be reported
        long beyondAll = future + 1_000L;
        assertTrue("Expected no XML parsing errors after the latest timestamp",
                StatusUtil.noXMLParsingErrorsOccurred(context, beyondAll));
    }
}
