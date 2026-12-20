package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class ElementPath_pop_6_SBTest {

    @Test
    public void testPop() {
        // Create a fresh ElementPath instance
        ElementPath elementPath = new ElementPath();

        // Initially the path should be empty
        assertEquals("", elementPath.getElementPath());

        // Push two elements onto the path
        elementPath.push("first");
        elementPath.push("second");

        // Verify that the path reflects both elements
        assertEquals("first/second", elementPath.getElementPath());

        // Pop once – the last element should be removed
        elementPath.pop();
        assertEquals("first", elementPath.getElementPath());

        // Pop again – the path should become empty
        elementPath.pop();
        assertEquals("", elementPath.getElementPath());

        // Popping an already empty path must be a no‑op and must not throw
        elementPath.pop();
        assertEquals("", elementPath.getElementPath());
    }
}
