package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;

public class StatusBase_toString_11_SBTest {

    @Test
    public void testToString() {
        // INFO level with origin, no throwable
        StatusBase infoStatus = new StatusBase() {};
        infoStatus.setLevel(Status.Level.INFO);
        infoStatus.setOrigin("MyOrigin");
        infoStatus.setMessage("Test message");
        String infoString = infoStatus.toString();
        assertEquals("INFO in MyOrigin - Test message", infoString);

        // WARN level without origin, with throwable
        StatusBase warnStatus = new StatusBase() {};
        warnStatus.setLevel(Status.Level.WARN);
        warnStatus.setMessage("Warn message");
        RuntimeException ex = new RuntimeException("boom");
        warnStatus.setThrowable(ex);
        String warnString = warnStatus.toString();
        assertEquals("WARN Warn message java.lang.RuntimeException: boom", warnString);

        // ERROR level without origin and without throwable
        StatusBase errorStatus = new StatusBase() {};
        errorStatus.setLevel(Status.Level.ERROR);
        errorStatus.setMessage("Error message");
        String errorString = errorStatus.toString();
        assertEquals("ERROR Error message", errorString);
    }
}
