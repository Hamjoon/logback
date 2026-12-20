package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

/**
 * Tests for {@link ElementPath#pop()}.
 */
public class ElementPath_pop_6_SBTest {

    @Test
    public void testPop() {
        // Create a fresh ElementPath instance
        ElementPath elementPath = new ElementPath();

        // Initially the internal part list should be empty
        List<String> parts = elementPath.getPartList();
        assertTrue("Initial part list should be empty", parts.isEmpty());

        // Push two elements and verify the list size
        elementPath.push("first");
        elementPath.push("second");
        assertEquals("Part list should contain two elements after pushes", 2, parts.size());
        assertEquals("Last element should be 'second'", "second", parts.get(parts.size() - 1));

        // Pop once: should remove the last element ("second")
        elementPath.pop();
        assertEquals("Part list should contain one element after first pop", 1, parts.size());
        assertEquals("Remaining element should be 'first'", "first", parts.get(0));

        // Pop again: should remove the remaining element ("first")
        elementPath.pop();
        assertTrue("Part list should be empty after second pop", parts.isEmpty());

        // Pop on an already empty list: should remain empty and not throw
        elementPath.pop();
        assertTrue("Part list should stay empty after pop on empty list", parts.isEmpty());
    }
}
