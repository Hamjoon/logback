package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StatusBase#getEffectiveLevel()}.
 *
 * The method should return the highest effective level among the
 * {@link StatusBase} itself and all of its children (recursively).
 */
public class StatusBase_getEffectiveLevel_6_SBTest {

    @Test
    public void testGetEffectiveLevel() {
        // ----- create a concrete StatusBase instance (parent) -----
        // Use the constructor that sets the level, message and origin.
        StatusBase parent = new StatusBase(10, "parent", null) {
            // No additional behavior required for the test.
        };

        // ----- child 1 : higher level (20) -----
        Status childHigh = Mockito.mock(Status.class);
        Mockito.when(childHigh.getEffectiveLevel()).thenReturn(20);
        parent.add(childHigh);

        // ----- child 2 : lower level (5) -----
        Status childLow = Mockito.mock(Status.class);
        Mockito.when(childLow.getEffectiveLevel()).thenReturn(5);
        parent.add(childLow);

        // The effective level of the parent must be the maximum of
        // its own level (10) and the children's effective levels (20, 5) => 20.
        int effective = parent.getEffectiveLevel();
        assertEquals("Effective level should be the maximum of parent and children", 20, effective);
    }
}
