package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class LayoutBase_getPresentationHeader_7_STest {

    @Test
    public void testGetPresentationHeader() {
        // Create a minimal concrete LayoutBase instance
        LayoutBase<String> layout = new LayoutBase<String>() {
            @Override
            public String doLayout(String event) {
                return null; // not relevant for this test
            }
        };

        // 1. By default the presentation header should be null
        assertThat("Default presentation header should be null",
                layout.getPresentationHeader(), nullValue());

        // 2. After setting a non‑null header, the getter must return the same value
        String header = "=== LOG HEADER ===";
        layout.setPresentationHeader(header);
        assertThat("Presentation header should match the value set",
                layout.getPresentationHeader(), is(header));

        // 3. Setting the header back to null should result in a null return value again
        layout.setPresentationHeader(null);
        assertThat("Presentation header should be null after resetting",
                layout.getPresentationHeader(), nullValue());
    }
}
