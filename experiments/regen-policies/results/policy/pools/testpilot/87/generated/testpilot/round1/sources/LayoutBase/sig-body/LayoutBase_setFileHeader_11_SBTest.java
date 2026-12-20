package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link LayoutBase#setFileHeader(String)}.
 */
public class LayoutBase_setFileHeader_11_SBTest {

    /**
     * Verifies that {@code setFileHeader} correctly stores the supplied header,
     * including handling of {@code null} values.
     */
    @Test
    public void testSetFileHeader() throws Exception {
        // Arrange: a minimal concrete LayoutBase implementation
        class TestLayout extends LayoutBase<String> {
            @Override
            public String doLayout(String event) {
                return null; // not relevant for this test
            }
        }

        TestLayout layout = new TestLayout();

        // Act & Assert: set a non‑null header
        String header = "MyHeader";
        layout.setFileHeader(header);

        Field fileHeaderField = LayoutBase.class.getDeclaredField("fileHeader");
        fileHeaderField.setAccessible(true);
        Object storedHeader = fileHeaderField.get(layout);
        assertEquals("The fileHeader field should contain the value set via setFileHeader",
                     header, storedHeader);

        // Act & Assert: set a null header
        layout.setFileHeader(null);
        Object storedNull = fileHeaderField.get(layout);
        assertNull("The fileHeader field should be null after setting a null header", storedNull);
    }
}
