package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ElementPath;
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
        assertEquals("After first push, size should be 1", 1, elementPath.getPartList().size());
        assertEquals("First element should be 'root'", "root", elementPath.getPartList().get(0));

        // Act & Assert: push second element and verify ordering
        elementPath.push("child");
        assertEquals("After second push, size should be 2", 2, elementPath.getPartList().size());
        assertThat("Elements should be in insertion order",
                elementPath.getPartList(),
                Matchers.contains("root", "child"));
    }
}
