package ch.qos.logback.core.html;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.Context;
import ch.qos.logback.core.html.HTMLLayout;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import org.mockito.Mockito;

/**
 * Tests for {@link HTMLLayoutBase#setPattern(String)}.
 */
public class HTMLLayoutBase_setPattern_1_SDTest {

    @Test
    public void testSetPattern() throws Exception {
        // Arrange: create a concrete HTMLLayout (which extends HTMLLayoutBase)
        HTMLLayout layout = new HTMLLayout();

        // Provide a mock Context – HTMLLayoutBase expects a non‑null context for pattern compilation.
        Context mockContext = Mockito.mock(Context.class);
        layout.setContext(mockContext);

        // Act: set a known conversion pattern
        String pattern = "%msg%n%level";
        layout.setPattern(pattern);

        // Assert: the private 'pattern' field of HTMLLayoutBase must contain the exact string we set.
        Field patternField = HTMLLayoutBase.class.getDeclaredField("pattern");
        patternField.setAccessible(true);
        String storedPattern = (String) patternField.get(layout);
        assertEquals("The pattern stored in HTMLLayoutBase should match the one supplied to setPattern.",
                     pattern, storedPattern);

        // Additionally, verify that the internal parser has been invoked by checking that the
        // 'head' field (the first node of the compiled pattern) is non‑null.
        Field headField = HTMLLayoutBase.class.getDeclaredField("head");
        headField.setAccessible(true);
        Object headNode = headField.get(layout);
        assertNotNull("The compiled pattern should produce a non‑null head node after setPattern.", headNode);
    }
}
