package ch.qos.logback.core.util;

import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileSize_equals_4_STest {

    @Test
    public void testEquals() {
        // equal values
        FileSize sizeA = new FileSize(1024L);
        FileSize sizeB = new FileSize(1024L);
        assertTrue("Objects with same size must be equal", sizeA.equals(sizeB));
        assertTrue("Equality must be symmetric", sizeB.equals(sizeA));
        assertTrue("Object must be equal to itself", sizeA.equals(sizeA));

        // different values
        FileSize sizeC = new FileSize(2048L);
        assertFalse("Objects with different size must not be equal", sizeA.equals(sizeC));

        // null comparison
        assertFalse("Object must not be equal to null", sizeA.equals(null));

        // different type comparison
        assertFalse("Object must not be equal to an instance of another class", sizeA.equals("1024"));
    }
}
