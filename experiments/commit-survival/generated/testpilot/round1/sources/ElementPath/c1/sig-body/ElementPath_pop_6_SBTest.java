package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class ElementPath_pop_6_SBTest {

    @Test
    public void testPop() {
        // Create a fresh ElementPath instance
        ElementPath path = new ElementPath();

        // Initially the path should be empty
        assertEquals("", path.getElementPath());

        // Push two elements and verify the combined path
        path.push("first");
        path.push("second");
        assertEquals("first/second", path.getElementPath());

        // Pop once: the last element should be removed
        path.pop();
        assertEquals("first", path.getElementPath());

        // Pop again: the remaining element should be removed, leaving an empty path
        path.pop();
        assertEquals("", path.getElementPath());

        // Pop on an already empty path should be a no‑op and must not throw
        try {
            path.pop();
        } catch (Exception e) {
            fail("pop() on an empty ElementPath should not throw an exception, but got: " + e);
        }
        // The path should still be empty
        assertEquals("", path.getElementPath());
    }
}
