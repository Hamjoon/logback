package ch.qos.logback.core.model;

import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import static org.junit.Assert.*;

// ch.qos.logback.core.model.TimestampModel
// protected void mirror(Model that)
public class TimestampModel_mirror_2_STest {

    /**
     * Subclass that exposes the protected {@code mirror} method for testing.
     */
    private static class TestableTimestampModel extends TimestampModel {
        void callMirror(Model that) {
            super.mirror(that);
        }
    }

    @Test
    public void testMirror() {
        // Prepare a source TimestampModel with known state
        TimestampModel source = new TimestampModel();
        source.setPattern("yyyy-MM-dd HH:mm:ss");
        source.setTimeZone("UTC");

        // Target instance that will receive the mirrored state
        TestableTimestampModel target = new TestableTimestampModel();

        // Perform the mirror operation
        target.callMirror(source);

        // Verify that the target now has the same values as the source
        assertEquals("Pattern should be mirrored", source.getPattern(), target.getPattern());
        assertEquals("TimeZone should be mirrored", source.getTimeZone(), target.getTimeZone());
    }
}
