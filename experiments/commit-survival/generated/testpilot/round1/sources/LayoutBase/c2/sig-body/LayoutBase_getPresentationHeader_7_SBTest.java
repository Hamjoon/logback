package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class LayoutBase_getPresentationHeader_7_SBTest {

    // Minimal concrete implementation of LayoutBase to allow instantiation.
    private static class DummyLayout extends LayoutBase<String> {
        @Override
        public String doLayout(String event) {
            // Not needed for this test.
            return null;
        }
    }

    @Test
    public void testGetPresentationHeader() {
        DummyLayout layout = new DummyLayout();

        // By default the presentation header should be null.
        assertNull("Default presentation header should be null", layout.getPresentationHeader());

        // Set a custom header and verify the getter returns the same value.
        String expectedHeader = "My Presentation Header";
        layout.setPresentationHeader(expectedHeader);
        assertEquals("Getter should return the header that was set", expectedHeader, layout.getPresentationHeader());
    }
}
