package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ElementPath_push_4_STest {

    @Test
    public void testPush() {
        // Create a fresh ElementPath instance
        ElementPath path = new ElementPath();

        // Initially the path should be empty
        assertTrue("Path should be empty initially", path.getPathAsList().isEmpty());

        // Push the first element and verify state
        path.push("root");
        assertFalse("Path should not be empty after first push", path.getPathAsList().isEmpty());
        assertEquals("root", path.getPath());

        // Push a second element and verify the combined path
        path.push("child");
        assertEquals("root/child", path.getPath());

        // Verify the internal list representation matches the pushes
        assertThat(path.getPathAsList(), Matchers.contains("root", "child"));

        // Pushing a null element should result in an IllegalArgumentException
        try {
            path.push(null);
            fail("Expected IllegalArgumentException when pushing null");
        } catch (IllegalArgumentException expected) {
            // Expected exception – test passes
        }
    }
}
