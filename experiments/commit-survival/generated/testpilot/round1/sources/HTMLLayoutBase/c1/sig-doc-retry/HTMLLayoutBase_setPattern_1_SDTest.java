package ch.qos.logback.core.html;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link HTMLLayoutBase#setPattern(String)}.
 *
 * The original test relied on {@code HTMLLayout} and {@code ILoggingEvent},
 * which are part of *logback‑classic* and are not available in the current
 * compilation class‑path.  To keep the test self‑contained we instantiate an
 * anonymous concrete subclass of {@link HTMLLayoutBase} (which is abstract)
 * and verify that the pattern is stored correctly after {@code start()}.
 */
public class HTMLLayoutBase_setPattern_1_SDTest {

    @Test
    public void testSetPattern() {
        // Arrange: create a concrete HTMLLayoutBase implementation
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {
            @Override
            public String getPresentationHeader() {
                return "";
            }

            @Override
            public String getPresentationFooter() {
                return "";
            }
        };
        Context ctx = new ContextBase();
        layout.setContext(ctx);

        // Act: set a simple pattern and start the layout (which compiles the pattern)
        layout.setPattern("%msg");
        layout.start();

        // Assert: the pattern stored in the layout matches the one we set
        assertEquals("%msg", layout.getPattern());
    }
}
