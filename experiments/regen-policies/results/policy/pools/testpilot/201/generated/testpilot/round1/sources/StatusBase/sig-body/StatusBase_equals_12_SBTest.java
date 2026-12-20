package ch.qos.logback.core.status;

import ch.qos.logback.core.status.StatusBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StatusBase_equals_12_SBTest {

    @Test
    public void testEquals() {
        // common timestamp for deterministic equality
        final long fixedTimestamp = 1_600_000_000L;

        // create two identical StatusBase instances
        StatusBase sb1 = new StatusBase(Status.ERROR, "same message") {
            {
                this.timestamp = fixedTimestamp;
            }
        };
        StatusBase sb2 = new StatusBase(Status.ERROR, "same message") {
            {
                this.timestamp = fixedTimestamp;
            }
        };

        // reflexive
        assertTrue("Object should be equal to itself", sb1.equals(sb1));

        // symmetric and consistent for equal objects
        assertTrue("Objects with same level, timestamp and message must be equal", sb1.equals(sb2));
        assertTrue("Equality must be symmetric", sb2.equals(sb1));
        assertEquals("hashCode must be consistent with equals", sb1.hashCode(), sb2.hashCode());

        // different level
        StatusBase sbDiffLevel = new StatusBase(Status.WARN, "same message") {
            {
                this.timestamp = fixedTimestamp;
            }
        };
        assertFalse("Different level should make objects unequal", sb1.equals(sbDiffLevel));

        // different timestamp
        StatusBase sbDiffTimestamp = new StatusBase(Status.ERROR, "same message") {
            {
                this.timestamp = fixedTimestamp + 1;
            }
        };
        assertFalse("Different timestamp should make objects unequal", sb1.equals(sbDiffTimestamp));

        // different message
        StatusBase sbDiffMessage = new StatusBase(Status.ERROR, "different message") {
            {
                this.timestamp = fixedTimestamp;
            }
        };
        assertFalse("Different message should make objects unequal", sb1.equals(sbDiffMessage));

        // null comparison
        assertFalse("Comparing with null must return false", sb1.equals(null));

        // different class comparison
        Object other = new Object();
        assertFalse("Comparing with an object of another class must return false", sb1.equals(other));
    }
}
