package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link NamedModel#equals(Object)}.
 */
public class NamedModel_equals_6_SBTest {

    @Test
    public void testEquals() {
        // Reflexive
        NamedModel modelA = new NamedModel();
        modelA.setName("alpha");
        assertTrue("Object must be equal to itself", modelA.equals(modelA));

        // Symmetric & same logical state
        NamedModel modelB = new NamedModel();
        modelB.setName("alpha");
        assertTrue("Objects with same name must be equal (A.equals(B))", modelA.equals(modelB));
        assertTrue("Objects with same name must be equal (B.equals(A))", modelB.equals(modelA));

        // Null comparison
        assertFalse("Object must not be equal to null", modelA.equals(null));

        // Different class (using a Mockito mock that extends NamedModel)
        NamedModel mockSubclass = Mockito.mock(NamedModel.class, Mockito.CALLS_REAL_METHODS);
        mockSubclass.setName("alpha");
        // Mockito creates a proxy that is not the same concrete class, so equals should be false
        assertFalse("Objects of different runtime class must not be equal", modelA.equals(mockSubclass));

        // Different name
        NamedModel modelC = new NamedModel();
        modelC.setName("beta");
        assertFalse("Objects with different names must not be equal", modelA.equals(modelC));

        // Ensure transitivity does not break (A == B, B == C => A == C) when names differ it should stay false
        NamedModel modelD = new NamedModel();
        modelD.setName("alpha");
        assertTrue("A and D should be equal (same name)", modelA.equals(modelD));
        assertFalse("D and C should not be equal (different name)", modelD.equals(modelC));
        assertFalse("A and C should not be equal (different name)", modelA.equals(modelC));
    }
}
