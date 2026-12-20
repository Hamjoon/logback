package ch.qos.logback.core.util;

import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileSize_equals_4_SBTest {

    @Test
    public void testEquals() {
        // Reflexive
        FileSize sizeA = new FileSize();
        sizeA.setSize(123L);
        assertTrue("Object should be equal to itself", sizeA.equals(sizeA));

        // Null comparison
        assertFalse("Object should not be equal to null", sizeA.equals(null));

        // Different class comparison
        assertFalse("Object should not be equal to an instance of another class", sizeA.equals("123"));

        // Equality with same size
        FileSize sizeB = new FileSize();
        sizeB.setSize(123L);
        assertTrue("Objects with the same size should be equal", sizeA.equals(sizeB));
        assertTrue("Symmetry: B should equal A", sizeB.equals(sizeA));

        // Inequality with different size
        FileSize sizeC = new FileSize();
        sizeC.setSize(456L);
        assertFalse("Objects with different sizes should not be equal", sizeA.equals(sizeC));
        assertFalse("Symmetry: C should not equal A", sizeC.equals(sizeA));
    }
}
