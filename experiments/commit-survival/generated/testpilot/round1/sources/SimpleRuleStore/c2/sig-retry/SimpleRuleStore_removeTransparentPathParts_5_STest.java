package ch.qos.logback.core.joran.spi;

// ch.qos.logback.core.joran.spi.SimpleRuleStore
// ElementPath removeTransparentPathParts(ElementPath originalElementPath)
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.List;
import java.lang.reflect.Method;

public class SimpleRuleStore_removeTransparentPathParts_5_STest {

    @Test
    public void testRemoveTransparentPathParts() throws Exception {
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

        // SimpleRuleStore requires a Context instance.
        Context context = new ContextBase();
        SimpleRuleStore store = new SimpleRuleStore(context);

        // Act: invoke the method under test.
        ElementPath cleanedPath = store.removeTransparentPathParts(originalPath);

        // Retrieve the internal element list via reflection (covers possible API differences).
        Method getElementPathMethod = cleanedPath.getClass().getMethod("getElementPath");
        @SuppressWarnings("unchecked")
        List<String> actualElements = (List<String>) getElementPathMethod.invoke(cleanedPath);

        // Assert: only the non‑transparent elements remain, preserving order.
        List<String> expectedElements = Arrays.asList(
                "myAppender",
                "layout",
                "encoder"
        );
        assertEquals("Transparent parts should be removed from the element path",
                expectedElements, actualElements);
    }
}
