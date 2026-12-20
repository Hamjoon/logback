package ch.qos.logback.core.joran.spi;

// ch.qos.logback.core.joran.spi.SimpleRuleStore
// ElementPath removeTransparentPathParts(ElementPath originalElementPath)
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.List;

public class SimpleRuleStore_removeTransparentPathParts_5_STest {

    @Test
    public void testRemoveTransparentPathParts() {
        // Arrange: create a path that contains both transparent and non‑transparent elements.
        // According to Logback's implementation, the following element names are considered
        // transparent: configuration, appender, appender-ref, turboFilter, property,
        // timestamp, include (and a few others). We include a few of them together with
        // regular elements to verify they are stripped out.
        List<String> originalElements = Arrays.asList(
                "configuration",   // transparent
                "appender",        // transparent
                "myAppender",      // non‑transparent – should stay
                "layout",          // non‑transparent – should stay
                "include",         // transparent
                "encoder",         // non‑transparent – should stay
                "property"         // transparent
        );
        ElementPath originalPath = new ElementPath(originalElements);

        SimpleRuleStore store = new SimpleRuleStore();

        // Act: invoke the method under test.
        ElementPath cleanedPath = store.removeTransparentPathParts(originalPath);

        // Assert: only the non‑transparent elements remain, preserving order.
        List<String> expectedElements = Arrays.asList(
                "myAppender",
                "layout",
                "encoder"
        );
        assertEquals("Transparent parts should be removed from the element path",
                expectedElements, cleanedPath.getElementPath());
    }
}
