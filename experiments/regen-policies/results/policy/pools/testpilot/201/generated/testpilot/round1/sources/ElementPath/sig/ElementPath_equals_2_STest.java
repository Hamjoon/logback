package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;

public class ElementPath_equals_2_STest {

    @Test
    public void testEquals() {
        // Reflexive
        ElementPath pathA = new ElementPath("root", "child");
        assertTrue("An object must be equal to itself", pathA.equals(pathA));

        // Symmetric & consistent with identical content
        ElementPath pathB = new ElementPath("root", "child");
        assertTrue("Objects with identical element sequences must be equal", pathA.equals(pathB));
        assertTrue("Symmetry: B should also be equal to A", pathB.equals(pathA));

        // Null comparison
        assertFalse("Any non‑null object must not be equal to null", pathA.equals(null));

        // Different type comparison
        assertFalse("Objects of unrelated types must not be equal", pathA.equals("some string"));

        // Different content (different element)
        ElementPath pathC = new ElementPath("root", "differentChild");
        assertFalse("Objects with different elements must not be equal", pathA.equals(pathC));

        // Different length (shorter path)
        ElementPath pathD = new ElementPath("root");
        assertFalse("Objects with different length must not be equal", pathA.equals(pathD));

        // Different length (longer path)
        ElementPath pathE = new ElementPath("root", "child", "grandchild");
        assertFalse("Objects with different length must not be equal", pathA.equals(pathE));
    }
}
