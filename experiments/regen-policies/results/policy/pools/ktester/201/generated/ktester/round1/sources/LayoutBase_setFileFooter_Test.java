package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class LayoutBase_setFileFooter_Test {

    private TestLayout layout;

    /**
     * Concrete implementation used only for testing purposes.
     */
    private static class TestLayout extends LayoutBase<String> {

        @Override
        public String doLayout(String event) {
            // No real layout logic needed for this test.
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        layout = new TestLayout();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference – helps the GC in larger test suites.
        layout = null;
    }

    @Test
    void setFileFooter_assignsValueThatCanBeRetrievedViaGetter() {
        // given
        String expectedFooter = "my-footer";
        // when
        layout.setFileFooter(expectedFooter);
        // then
        assertEquals(expectedFooter, layout.getFileFooter(), "The footer set via setFileFooter should be returned by getFileFooter");
    }

    @Test
    void setFileFooter_overwritesPreviousValue() {
        // given
        layout.setFileFooter("first-footer");
        String newFooter = "second-footer";
        // when
        layout.setFileFooter(newFooter);
        // then
        assertEquals(newFooter, layout.getFileFooter(), "Subsequent calls to setFileFooter should overwrite the previous value");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = { "   ", "\t\n" })
    void setFileFooter_acceptsNullOrBlankValues(String footer) {
        // when
        layout.setFileFooter(footer);
        // then
        assertEquals(footer, layout.getFileFooter(), "setFileFooter should store null, empty or whitespace strings unchanged");
    }

    @Test
    void setFileFooter_handlesVeryLongString() {
        // given
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 10_000; i++) {
            sb.append("a");
        }
        String longFooter = sb.toString();
        // when
        layout.setFileFooter(longFooter);
        // then
        assertEquals(longFooter, layout.getFileFooter(), "setFileFooter should correctly store a very long string");
    }

    @Test
    void setFileFooter_doesNotAffectOtherHeaders() {
        // given – set other fields to distinct values
        layout.setFileHeader("header");
        layout.setPresentationHeader("pres-header");
        layout.setPresentationFooter("pres-footer");
        // when – only the file footer is changed
        layout.setFileFooter("only-footer");
        // then – only fileFooter changes, others stay as they were
        assertEquals("header", layout.getFileHeader(), "File header should remain unchanged");
        assertEquals("pres-header", layout.getPresentationHeader(), "Presentation header should remain unchanged");
        assertEquals("pres-footer", layout.getPresentationFooter(), "Presentation footer should remain unchanged");
        assertEquals("only-footer", layout.getFileFooter(), "File footer should reflect the newly set value");
    }
}
