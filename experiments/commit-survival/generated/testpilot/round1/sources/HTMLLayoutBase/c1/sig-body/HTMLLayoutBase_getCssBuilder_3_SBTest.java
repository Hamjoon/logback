package ch.qos.logback.core.html;

import ch.qos.logback.core.html.HTMLLayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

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
        };

        // The CssBuilder should be instantiated by the base class (not null)
        assertNotNull("CssBuilder should not be null after construction", layout.getCssBuilder());

        // Subsequent calls must return the same instance (reference equality)
        HTMLLayoutBase.CssBuilder first = layout.getCssBuilder();
        HTMLLayoutBase.CssBuilder second = layout.getCssBuilder();
        assertSame("Multiple calls to getCssBuilder() must return the same object", first, second);

        // The returned object must be of the expected inner type
        assertTrue("Returned object should be an instance of HTMLLayoutBase.CssBuilder",
                first instanceof HTMLLayoutBase.CssBuilder);
    }
}
