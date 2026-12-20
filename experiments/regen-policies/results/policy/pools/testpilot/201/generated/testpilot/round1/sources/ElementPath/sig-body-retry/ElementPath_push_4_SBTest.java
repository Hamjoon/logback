package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class ElementPath_push_4_SBTest {

    @Test
    public void testPushAndPop() {
        // Create a fresh ElementPath instance
        ElementPath elementPath = new ElementPath();

        // Initially the path should be empty (toString is overridden to return the path)
        assertEquals("", elementPath.toString());

        // Push the first element and verify the path
        elementPath.push("first");
        assertEquals("first", elementPath.toString());

        // Push a second element and verify the combined path
        elementPath.push("second");
        assertEquals("first/second", elementPath.toString());

        // Push a third element and verify again
        elementPath.push("third");
        assertEquals("first/second/third", elementPath.toString());

        // Pop elements one by one and verify the path after each pop
        elementPath.pop(); // removes "third"
        assertEquals("first/second", elementPath.toString());

        elementPath.pop(); // removes "second"
        assertEquals("first", elementPath.toString());

        elementPath.pop(); // removes "first"
        assertEquals("", elementPath.toString());
    }
}
