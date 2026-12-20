package ch.qos.logback.core.util;

import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileSize_equals_4_SBTest {

    @Test
    public void testEquals() {
        // same instance
        FileSize sizeA = new FileSize(1024L);
        assertTrue("An object must be equal to itself", sizeA.equals(sizeA));

        // different instances, same size
        FileSize sizeB = new FileSize(1024L);
        assertTrue("Different instances with the same size must be equal", sizeA.equals(sizeB));
        assertTrue("Equality must be symmetric", sizeB.equals(sizeA));

        // different size
        FileSize sizeC = new FileSize(2048L);
        assertFalse("Instances with different sizes must not be equal", sizeA.equals(sizeC));

        // null comparison
        assertFalse("Comparison with null must return false", sizeA.equals(null));

        // different class
        Object notAFileSize = "I am not a FileSize";
        assertFalse("Comparison with an object of another class must return false", sizeA.equals(notAFileSize));
    }
}
