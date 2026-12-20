package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;

public class StatusBase_toString_11_SBTest {

    @Test
    public void testToString() {
        // -------------------------------------------------
        // 1) INFO level, with origin and throwable
        // -------------------------------------------------
        RuntimeException ex = new RuntimeException("boom");
        StatusBase sbInfo = new StatusBase(Status.INFO, "Test message", "MyOrigin", ex) {};

        String expectedInfo = "INFO in MyOrigin - Test message " + ex.toString();
        assertEquals("toString() with INFO, origin and throwable", expectedInfo, sbInfo.toString());

        // -------------------------------------------------
        // 2) WARN level, without origin and throwable
        // -------------------------------------------------
        StatusBase sbWarn = new StatusBase(Status.WARN, "Only message", null) {};

        String expectedWarn = "WARN - Only message";
        assertEquals("toString() with WARN, no origin, no throwable", expectedWarn, sbWarn.toString());

        // -------------------------------------------------
        // 3) ERROR level, with origin but without throwable
        // -------------------------------------------------
        StatusBase sbError = new StatusBase(Status.ERROR, "Error occurred", "OriginX") {};

        String expectedError = "ERROR in OriginX - Error occurred";
        assertEquals("toString() with ERROR and origin", expectedError, sbError.toString());
    }
}
