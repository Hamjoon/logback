package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link LayoutBase#getPresentationHeader()}.
 */
public class LayoutBase_getPresentationHeader_7_STest {

    /**
     * Verifies that the default presentation header is {@code null} and that
     * a value set via {@link LayoutBase#setPresentationHeader(String)} is
     * returned unchanged by {@link LayoutBase#getPresentationHeader()}.
     */
    @Test
    public void testGetPresentationHeader() {
        // LayoutBase is abstract, so we create a minimal concrete subclass.
        LayoutBase<Object> layout = new LayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                // Not needed for this test.
                return null;
            }
        };

        // 1. The default header should be null.
        assertNull("Default presentation header should be null", layout.getPresentationHeader());

        // 2. After setting a header, the same value should be returned.
        String expectedHeader = "=== LOG START ===";
        layout.setPresentationHeader(expectedHeader);
        assertEquals("Presentation header should match the value that was set",
                     expectedHeader, layout.getPresentationHeader());

        // 3. Setting the header to null should revert to null.
        layout.setPresentationHeader(null);
        assertNull("Presentation header should be null after being set to null",
                   layout.getPresentationHeader());
    }
}
