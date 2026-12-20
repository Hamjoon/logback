package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;

public class StatusBase_toString_11_SBTest {

    @Test
    public void testToString() {
        // ----- simple INFO without origin or throwable
        StatusBase sb = new StatusBase() { };
        sb.setLevel(Status.INFO);
        sb.setMessage("simpleMessage");
        assertEquals("INFO - simpleMessage", sb.toString());

        // ----- INFO with origin, still no throwable
        sb.setOrigin("MyOrigin");
        assertEquals("INFO in MyOrigin - simpleMessage", sb.toString());

        // ----- change level to WARN, keep origin
        sb.setLevel(Status.WARN);
        assertEquals("WARN in MyOrigin - simpleMessage", sb.toString());

        // ----- add a throwable
        RuntimeException ex = new RuntimeException("boom");
        sb.setThrowable(ex);
        String expectedWithThrowable = "WARN in MyOrigin - simpleMessage " + ex.toString();
        assertEquals(expectedWithThrowable, sb.toString());

        // ----- ERROR level, null origin, with throwable
        StatusBase sb2 = new StatusBase() { };
        sb2.setLevel(Status.ERROR);
        sb2.setMessage("errorMsg");
        IllegalStateException ise = new IllegalStateException("bad state");
        sb2.setThrowable(ise);
        // origin is null, so format should be: "ERROR - errorMsg <throwable>"
        String expectedError = "ERROR - errorMsg " + ise.toString();
        assertEquals(expectedError, sb2.toString());
    }
}
