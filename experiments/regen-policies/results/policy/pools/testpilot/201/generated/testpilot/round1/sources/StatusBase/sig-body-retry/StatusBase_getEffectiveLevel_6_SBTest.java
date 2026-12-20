package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StatusBase#getEffectiveLevel()}.
 */
public class StatusBase_getEffectiveLevel_6_SBTest {

    @Test
    public void testGetEffectiveLevel() {
        // Create a concrete instance of StatusBase via an anonymous subclass,
        // using the constructor that sets the initial level.
        StatusBase parent = new StatusBase(10, "parent", null) {
            // No additional behaviour needed.
        };

        // Scenario 1: no children – effective level should equal the parent's level.
        assertEquals("Effective level without children should be the parent's level",
                10, parent.getEffectiveLevel());

        // Mock a child status that reports a higher effective level.
        Status highChild = Mockito.mock(Status.class);
        Mockito.when(highChild.getEffectiveLevel()).thenReturn(20);
        parent.add(highChild);

        // Mock another child status that reports a lower effective level.
        Status lowChild = Mockito.mock(Status.class);
        Mockito.when(lowChild.getEffectiveLevel()).thenReturn(5);
        parent.add(lowChild);

        // The effective level should be the maximum of the parent's level and all children.
        int effective = parent.getEffectiveLevel();
        assertEquals("Effective level should be the maximum of parent and children levels",
                20, effective);
    }
}
