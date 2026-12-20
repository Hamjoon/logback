package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class LayoutBase_setPresentationHeader_Test {

    /**
     * Instance of a concrete {@link LayoutBase} used for testing.
     */
    private LayoutBase<Object> layout;

    @BeforeEach
    void setupBeforeEach() {
        // Create a minimal concrete subclass of the abstract LayoutBase.
        layout = new LayoutBase<Object>() {

            @Override
            public String doLayout(Object event) {
                // Not relevant for the current test.
                return null;
            }
        };
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the reference to help GC and avoid accidental reuse.
        layout = null;
    }

    @Test
    void setPresentationHeader_assignsHeaderCorrectly() {
        // given
        String expectedHeader = "Test Presentation Header";
        // when
        layout.setPresentationHeader(expectedHeader);
        // then
        assertEquals(expectedHeader, layout.getPresentationHeader(), "The presentation header should be stored and returned unchanged.");
    }

    /**
     * Executes all test cases for {@code setPresentationHeader}.
     */
    @Test
    void setPresentationHeader_behaviour() {
        // -----------------------------------------------------------------
        // 1. Typical usage: non‑null, non‑empty header.
        // -----------------------------------------------------------------
        String typicalHeader = "Header1";
        layout.setPresentationHeader(typicalHeader);
        assertEquals(typicalHeader, layout.getPresentationHeader(), "Typical header should be stored and returned unchanged.");
        // -----------------------------------------------------------------
        // 2. Setting the header to {@code null}.
        // -----------------------------------------------------------------
        layout.setPresentationHeader(null);
        assertNull(layout.getPresentationHeader(), "Header set to null should result in a null getter value.");
        // -----------------------------------------------------------------
        // 3. Empty string is a valid value.
        // -----------------------------------------------------------------
        layout.setPresentationHeader("");
        assertEquals("", layout.getPresentationHeader(), "Empty string header should be stored and returned unchanged.");
        // -----------------------------------------------------------------
        // 4. Very long header (10 000 'a's).
        // -----------------------------------------------------------------
        StringBuilder sb = new StringBuilder(10_000);
        for (int i = 0; i < 10_000; i++) {
            sb.append('a');
        }
        String longHeader = sb.toString();
        layout.setPresentationHeader(longHeader);
        assertEquals(longHeader, layout.getPresentationHeader(), "Long header should be stored and returned unchanged.");
        // -----------------------------------------------------------------
        // 5. Header containing special characters and Unicode.
        // -----------------------------------------------------------------
        String specialHeader = "Header\nWith\r\nTabs\tAnd Unicode ☃";
        layout.setPresentationHeader(specialHeader);
        assertEquals(specialHeader, layout.getPresentationHeader(), "Header with new‑lines, tabs and Unicode should be stored unchanged.");
        // -----------------------------------------------------------------
        // 6. Setting the header twice – the last value wins.
        // -----------------------------------------------------------------
        layout.setPresentationHeader("First");
        layout.setPresentationHeader("Second");
        assertEquals("Second", layout.getPresentationHeader(), "When set twice, the last header value should be returned.");
        // -----------------------------------------------------------------
        // 7. Ensure that setting presentationHeader does not affect fileHeader.
        // -----------------------------------------------------------------
        layout.setFileHeader("FileHeader");
        layout.setPresentationHeader("PresHeader");
        assertEquals("FileHeader", layout.getFileHeader(), "Setting presentationHeader must not modify the fileHeader value.");
    }
}
