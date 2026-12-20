package ch.qos.logback.core.model;

import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests the protected {@code mirror(Model)} method of {@link TimestampModel}.
 * The test class resides in the same package, therefore it can invoke the
 * protected method directly.
 */
public class TimestampModel_mirror_2_SBTest {

    @Test
    public void testMirror() {
        // -----------------------------------------------------------------
        // Prepare a source TimestampModel with distinct field values.
        // -----------------------------------------------------------------
        TimestampModel source = new TimestampModel();
        source.datePattern = "yyyy-MM-dd HH:mm:ss";
        source.timeReference = "Context";
        source.scopeStr = "myScope";

        // -----------------------------------------------------------------
        // Prepare a target TimestampModel with different initial values.
        // -----------------------------------------------------------------
        TimestampModel target = new TimestampModel();
        target.datePattern = "oldPattern";
        target.timeReference = "oldReference";
        target.scopeStr = "oldScope";

        // -----------------------------------------------------------------
        // Invoke the protected mirror method (accessible because the test
        // class is in the same package) and verify that all fields are
        // copied from source to target.
        // -----------------------------------------------------------------
        target.mirror(source);

        assertEquals("datePattern should be copied", source.datePattern, target.datePattern);
        assertEquals("timeReference should be copied", source.timeReference, target.timeReference);
        assertEquals("scopeStr should be copied", source.scopeStr, target.scopeStr);

        // -----------------------------------------------------------------
        // Verify that a ClassCastException is thrown when the argument is
        // not a TimestampModel (the method casts the argument without checks).
        // -----------------------------------------------------------------
        Model unrelated = Mockito.mock(Model.class);
        try {
            target.mirror(unrelated);
            fail("Expected ClassCastException when mirroring a non‑TimestampModel");
        } catch (ClassCastException expected) {
            // expected path
        }
    }
}
