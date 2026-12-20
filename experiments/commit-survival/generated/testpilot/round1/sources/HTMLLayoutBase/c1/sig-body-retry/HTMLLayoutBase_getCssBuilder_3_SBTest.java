package ch.qos.logback.core.html;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Collections;
import java.util.Map;

/**
 * Test that {@link HTMLLayoutBase#getCssBuilder()} returns a non‑null,
 * singleton instance of the (package‑private) {@code CssBuilder} class.
 *
 * The original test failed because:
 * <ul>
 *   <li>the anonymous subclass did not implement the abstract
 *       {@code getDefaultConverterMap()} method;</li>
 *   <li>the inner {@code CssBuilder} class is not public, so it cannot be
 *       referenced directly from the test code.</li>
 * </ul>
 * This version implements the missing abstract method and treats the
 * returned builder as an {@code Object}, using reflection only to verify
 * that its concrete class name ends with {@code "CssBuilder"}.
 */
public class HTMLLayoutBase_getCssBuilder_3_SBTest {

    @Test
    public void testGetCssBuilder() {
        // Create a concrete instance of the abstract HTMLLayoutBase
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                // No actual layout needed for this test
                return null;
            }

            @Override
            protected Map<String, String> getDefaultConverterMap() {
                // The base class requires this method; an empty map is sufficient for the test
                return Collections.emptyMap();
            }
        };

        // The CssBuilder should be instantiated by the base class (not null)
        assertNotNull("CssBuilder should not be null after construction", layout.getCssBuilder());

        // Subsequent calls must return the same instance (reference equality)
        Object first = layout.getCssBuilder();
        Object second = layout.getCssBuilder();
        assertSame("Multiple calls to getCssBuilder() must return the same object", first, second);

        // The concrete class name should indicate that it is the expected inner type
        String className = first.getClass().getSimpleName();
        assertTrue("Returned object should be an instance of the inner CssBuilder class",
                className.endsWith("CssBuilder"));
    }
}
