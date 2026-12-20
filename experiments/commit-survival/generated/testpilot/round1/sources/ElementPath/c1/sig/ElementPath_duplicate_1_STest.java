package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class ElementPath_duplicate_1_STest {

    @Test
    public void testDuplicate() {
        // Duplicate an empty ElementPath
        ElementPath emptyOriginal = new ElementPath();
        ElementPath emptyCopy = emptyOriginal.duplicate();
        assertNotSame("Duplicate should create a new instance", emptyOriginal, emptyCopy);
        assertEquals("Empty paths must be equal", emptyOriginal.toString(), emptyCopy.toString());

        // Build a non‑empty path
        emptyOriginal.push("configuration");
        emptyOriginal.push("appender");
        emptyOriginal.push("file");

        // Duplicate the populated path
        ElementPath populatedCopy = emptyOriginal.duplicate();
        assertNotSame("Duplicate should create a new instance", emptyOriginal, populatedCopy);
        assertEquals("Duplicated path must have the same content", emptyOriginal.toString(), populatedCopy.toString());

        // Mutate the original after duplication
        emptyOriginal.pop(); // removes "file"

        // The copy must remain unchanged
        assertNotEquals("Copy must stay unchanged after original is mutated", emptyOriginal.toString(), populatedCopy.toString());
        assertTrue("Copy should still contain the popped element", populatedCopy.toString().contains("file"));
    }
}
