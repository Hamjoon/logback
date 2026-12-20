package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class ElementPath_get_5_SBTest {

    @Test
    public void testGet() {
        // Arrange: build a simple element path using the public API
        ElementPath path = new ElementPath();
        path.push("configuration");
        path.push("appender");
        path.push("encoder");

        // Act & Assert: verify that each index returns the expected element
        assertEquals("configuration", path.get(0));
        assertEquals("appender",      path.get(1));
        assertEquals("encoder",       path.get(2));

        // Assert: requesting an index beyond the list size should throw IndexOutOfBoundsException
        assertThrows(IndexOutOfBoundsException.class, () -> path.get(3));

        // Assert: requesting a negative index should also throw IndexOutOfBoundsException
        assertThrows(IndexOutOfBoundsException.class, () -> path.get(-1));
    }
}
