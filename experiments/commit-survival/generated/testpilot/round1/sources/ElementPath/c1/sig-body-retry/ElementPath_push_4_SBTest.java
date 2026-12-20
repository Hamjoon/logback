package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ElementPath_push_4_SBTest {

    @Test
    public void testPush() {
        // Arrange: create a fresh ElementPath instance
        ElementPath elementPath = new ElementPath();

        // Act & Assert: push first element and verify state
        elementPath.push("root");
        assertEquals("After first push, depth should be 1", 1, elementPath.getDepth());
        assertEquals("First element should be 'root'", "root", elementPath.getElement(0));

        // Act & Assert: push second element and verify ordering
        elementPath.push("child");
        assertEquals("After second push, depth should be 2", 2, elementPath.getDepth());
        assertThat("Elements should be in insertion order",
                java.util.Arrays.asList(elementPath.getElement(0), elementPath.getElement(1)),
                Matchers.contains("root", "child"));
    }
}
