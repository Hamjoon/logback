package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Fixed test for {@link StatusBase#getTimestamp()}.
 * <p>
 * The original test failed because {@code StatusBase} does not provide a no‑arg
 * constructor.  It only offers constructors that require a level, a message and
 * an origin (and optionally a {@code Throwable}).  To instantiate a concrete
 * instance we create a tiny concrete subclass that forwards to one of those
 * constructors and implements the single abstract {@code add(Status)} method.
 */
public class StatusBase_getTimestamp_10_STest {

    /** Simple concrete implementation of the abstract {@code StatusBase}. */
    private static class DummyStatus extends StatusBase {
        DummyStatus() {
            // Use arbitrary but valid arguments for the super‑constructor.
            super(0, "dummy", null);
        }

        @Override
        public void add(Status status) {
            // No‑op – this test does not need any aggregation behaviour.
        }
    }

    @Test
    public void testGetTimestamp() throws Exception {
        // Capture the time just before construction
        long before = System.currentTimeMillis();

        // Instantiate the concrete subclass
        StatusBase status = new DummyStatus();

        // Capture the time just after construction
        long after = System.currentTimeMillis();

        // The timestamp set by the constructor should lie between before and after
        long ts = status.getTimestamp();
        assertTrue("Timestamp should be set during construction", ts >= before && ts <= after);

        // Now forcibly set a known timestamp via reflection and verify the getter returns it
        Field timestampField = StatusBase.class.getDeclaredField("timestamp");
        timestampField.setAccessible(true);
        long expected = 123456789L;
        timestampField.setLong(status, expected);

        assertEquals("Getter should return the value set reflectively", expected, status.getTimestamp());
    }
}
