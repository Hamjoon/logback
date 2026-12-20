package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class LayoutBase_setPresentationFooter_Test {

    private TestLayout layout;

    /**
     * Simple concrete subclass of {@link LayoutBase} used for testing.
     * The {@code doLayout} method is not needed for the current tests, so we
     * provide a minimal implementation that returns an empty string.
     */
    private static class TestLayout extends LayoutBase<Object> {

        @Override
        public String doLayout(Object event) {
            // No actual layout logic required for the tests that only verify
            // getter/setter behaviour of presentationFooter.
            return "";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        layout = new TestLayout();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly drop the reference; helps the garbage collector in long test suites.
        layout = null;
    }

    @Test
    void setPresentationFooter_assignsValueCorrectly() {
        // given
        String expectedFooter = "My Footer";
        // when
        layout.setPresentationFooter(expectedFooter);
        // then
        assertEquals(expectedFooter, layout.getPresentationFooter(), "The presentation footer should be the value that was set.");
    }

    @Test
    void setPresentationFooter_doesNotAlterOtherFields() {
        // given
        String header = "Header";
        String fileHeader = "FileHeader";
        String fileFooter = "FileFooter";
        layout.setPresentationHeader(header);
        layout.setFileHeader(fileHeader);
        layout.setFileFooter(fileFooter);
        // when
        layout.setPresentationFooter("New Footer");
        // then
        assertEquals(header, layout.getPresentationHeader(), "Presentation header must remain unchanged.");
        assertEquals(fileHeader, layout.getFileHeader(), "File header must remain unchanged.");
        assertEquals(fileFooter, layout.getFileFooter(), "File footer must remain unchanged.");
    }

    @Test
    void setPresentationFooter_acceptsNull() {
        // given
        layout.setPresentationFooter("initial");
        // when
        layout.setPresentationFooter(null);
        // then
        assertNull(layout.getPresentationFooter(), "Setting a null footer should result in a null value being stored.");
    }

    /**
     * Parameterized test that checks the behaviour of {@code setPresentationFooter}
     * with a variety of inputs, including {@code null}, empty string and
     * typical/long strings.
     */
    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = { "Simple footer", "   Leading and trailing spaces   ", "Lorem ipsum dolor sit amet, consectetur adipiscing elit. " + "Sed do eiusmod tempor incididunt ut labore et dolore magna aliqua." })
    void setPresentationFooter_variousInputs(String input) {
        // when
        layout.setPresentationFooter(input);
        // then
        assertEquals(input, layout.getPresentationFooter(), () -> "The presentation footer should be exactly the value supplied: " + input);
    }

    @Test
    void setPresentationFooter_multipleCallsOverridePreviousValue() {
        // given
        layout.setPresentationFooter("First");
        assertEquals("First", layout.getPresentationFooter(), "Initial set should store the first value.");
        // when
        layout.setPresentationFooter("Second");
        // then
        assertEquals("Second", layout.getPresentationFooter(), "A subsequent call must override the previous footer value.");
    }
}
