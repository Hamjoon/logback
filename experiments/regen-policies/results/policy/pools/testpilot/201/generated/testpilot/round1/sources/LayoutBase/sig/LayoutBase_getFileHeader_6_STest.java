package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link LayoutBase#getFileHeader()}.
 */
public class LayoutBase_getFileHeader_6_STest {

    @Test
    public void testGetFileHeader() {
        // Create a concrete LayoutBase instance via an anonymous subclass
        LayoutBase<Object> layout = new LayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                // Not relevant for this test
                return null;
            }
        };

        // By default the file header should be null
        assertNull("File header should be null before it is set", layout.getFileHeader());

        // Set a custom file header
        String expectedHeader = "=== LOG FILE HEADER ===\n";
        layout.setFileHeader(expectedHeader);

        // Verify that getFileHeader returns the value that was set
        assertEquals("File header should match the value set via setFileHeader()", expectedHeader,
                layout.getFileHeader());

        // Change the header to another value and verify again
        String anotherHeader = ">>> New Header <<<";
        layout.setFileHeader(anotherHeader);
        assertThat("File header should reflect the most recent value",
                layout.getFileHeader(), Matchers.is(anotherHeader));
    }
}
