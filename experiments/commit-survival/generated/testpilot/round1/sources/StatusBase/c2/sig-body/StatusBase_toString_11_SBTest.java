package ch.qos.logback.core.status;

import ch.qos.logback.core.status.StatusBase;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;

public class StatusBase_toString_11_SBTest {

    @Test
    public void testToString() {
        // -------------------------------------------------
        // 1) INFO level, with origin and throwable
        // -------------------------------------------------
        StatusBase sbInfo = new StatusBase() {};
        sbInfo.setLevel(Status.INFO);
        sbInfo.setOrigin("MyOrigin");
        sbInfo.setMessage("Test message");
        RuntimeException ex = new RuntimeException("boom");
        sbInfo.setThrowable(ex);

        String expectedInfo = "INFO in MyOrigin - Test message " + ex.toString();
        assertEquals("toString() with INFO, origin and throwable", expectedInfo, sbInfo.toString());

        // -------------------------------------------------
        // 2) WARN level, without origin and throwable
        // -------------------------------------------------
        StatusBase sbWarn = new StatusBase() {};
        sbWarn.setLevel(Status.WARN);
        sbWarn.setMessage("Only message");

        String expectedWarn = "WARN Only message";
        assertEquals("toString() with WARN, no origin, no throwable", expectedWarn, sbWarn.toString());

        // -------------------------------------------------
        // 3) ERROR level, with origin but without throwable
        // -------------------------------------------------
        StatusBase sbError = new StatusBase() {};
        sbError.setLevel(Status.ERROR);
        sbError.setOrigin("OriginX");
        sbError.setMessage("Error occurred");

        String expectedError = "ERROR in OriginX - Error occurred";
        assertEquals("toString() with ERROR and origin", expectedError, sbError.toString());
    }
}
