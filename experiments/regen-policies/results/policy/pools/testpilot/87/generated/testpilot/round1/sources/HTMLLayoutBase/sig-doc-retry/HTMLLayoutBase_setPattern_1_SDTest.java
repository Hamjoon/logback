package ch.qos.logback.core.html;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.Context;
import ch.qos.logback.core.html.HTMLLayoutBase;
import ch.qos.logback.classic.spi.ILoggingEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import org.mockito.Mockito;

/**
 * Tests for {@link HTMLLayoutBase#setPattern(String)}.
 */
public class HTMLLayoutBase_setPattern_1_SDTest {

    /**
     * A minimal concrete implementation of {@link HTMLLayoutBase} that can be instantiated
     * for the purpose of testing {@code setPattern}. All abstract methods are given trivial
     * implementations because the test only cares about the pattern‑compilation side‑effects.
     */
    private static class MinimalHTMLLayout extends HTMLLayoutBase<ILoggingEvent> {
        @Override
        public String getContentType() {
            return "text/html";
        }

        @Override
        public String getHeader() {
            return "";
        }

        @Override
        public String getFooter() {
            return "";
        }

        @Override
        public String doLayout(ILoggingEvent event) {
            // No real formatting needed for this test.
            return "";
        }
    }

    @Test
    public void testSetPattern() throws Exception {
        // Arrange: create a concrete HTMLLayout (which extends HTMLLayoutBase)
        HTMLLayoutBase<ILoggingEvent> layout = new MinimalHTMLLayout();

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
