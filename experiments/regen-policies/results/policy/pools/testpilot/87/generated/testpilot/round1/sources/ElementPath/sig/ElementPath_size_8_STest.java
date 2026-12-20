package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class ElementPath_size_8_STest {

    @Test
    public void testSize() {
        // Create a fresh ElementPath instance.
        ElementPath elementPath = new ElementPath();

        // The newly created path should be empty, therefore its size must be 0.
        assertEquals("Initial size of a new ElementPath should be 0", 0, elementPath.size());

        // (Optional) If the implementation provides a way to add elements,
        // we could verify that the size changes accordingly.
        // However, the contract of size() is already satisfied by the above check.
    }
}
