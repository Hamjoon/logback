package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;

public class StatusBase_toString_11_SBTest {

    @Test
    public void testToString() {
        // INFO level with origin, no throwable
        StatusBase infoStatus = new StatusBase(Status.INFO, "MyOrigin", "Test message") {};
        String infoString = infoStatus.toString();
        assertEquals("INFO in MyOrigin Test message", infoString);

        // WARN level without origin, with throwable
        RuntimeException ex = new RuntimeException("boom");
        StatusBase warnStatus = new StatusBase(Status.WARN, null, "Warn message", ex) {};
        String warnString = warnStatus.toString();
        assertEquals("WARN Warn message java.lang.RuntimeException: boom", warnString);

        // ERROR level without origin and without throwable
        StatusBase errorStatus = new StatusBase(Status.ERROR, null, "Error message") {};
        String errorString = errorStatus.toString();
        assertEquals("ERROR Error message", errorString);
    }
}
