package ch.qos.logback.core.util;

import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileSize_equals_4_STest {

    @Test
    public void testEquals() {
        // same size, different instances
        FileSize sizeA = new FileSize(1024L);
        FileSize sizeB = new FileSize(1024L);
        assertTrue("Objects with the same size should be equal", sizeA.equals(sizeB));
        assertTrue("Symmetry: B should equal A", sizeB.equals(sizeA));

        // same instance
        assertTrue("Object should be equal to itself", sizeA.equals(sizeA));

        // different size
        FileSize sizeC = new FileSize(2048L);
        assertFalse("Objects with different sizes must not be equal", sizeA.equals(sizeC));

        // null comparison
        assertFalse("Object should not be equal to null", sizeA.equals(null));

        // different type comparison
        assertFalse("Object should not be equal to an instance of another class", sizeA.equals("1024"));
    }
}
