package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class LayoutBase_setPresentationHeader_Test {

    private TestLayout layout;

    /**
     * Concrete test implementation of {@link LayoutBase}.
     */
    private static class TestLayout extends LayoutBase<String> {

        @Override
        public String getContentType() {
            return "text/plain";
        }

        @Override
        public String getFileHeader() {
            return fileHeader;
        }

        @Override
        public String getFileFooter() {
            return fileFooter;
        }

        @Override
        public String getPresentationHeader() {
            return presentationHeader;
        }

        @Override
        public String getPresentationFooter() {
            return presentationFooter;
        }

        @Override
        public void start() {
            started = true;
        }

        @Override
        public void stop() {
            started = false;
        }

        /**
         * The only abstract method left to implement from {@link LayoutBase}.
         * For the purpose of these tests the concrete behaviour is irrelevant,
         * so we simply return the supplied event unchanged.
         */
        @Override
        public String doLayout(String event) {
            return event;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        layout = new TestLayout();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly discard the reference; helps GC in larger suites.
        layout = null;
    }

    /**
     * Supplies the test data for {@link #setPresentationHeader_basicFunctionality(String, String)}.
     * The data mirrors the JSON test cases:
     * <ul>
     *   <li>Normal non‑empty string</li>
     *   <li>Empty string</li>
     *   <li>Null value</li>
     * </ul>
     *
     * @return a stream of arguments (header, expected)
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> presentationHeaderProvider() {
        return Stream.of(// Normal non‑empty string
        org.junit.jupiter.params.provider.Arguments.of("Header Text", "Header Text"), // Empty string
        org.junit.jupiter.params.provider.Arguments.of("", ""), // Null value
        org.junit.jupiter.params.provider.Arguments.of(null, null));
    }

    @Test
    void setPresentationHeader_assignsProvidedValue() {
        // given
        String expectedHeader = "myPresentationHeader";
        // when
        layout.setPresentationHeader(expectedHeader);
        // then
        assertEquals(expectedHeader, layout.getPresentationHeader(), "The presentationHeader should be set to the value passed to setPresentationHeader");
    }

    @Test
    void setPresentationHeader_allowsNullValue() {
        // given
        String expectedHeader = null;
        // when
        layout.setPresentationHeader(expectedHeader);
        // then
        assertNull(layout.getPresentationHeader(), "The presentationHeader should be null after setting a null value");
    }

    /**
     * Parameterized test covering the "setPresentationHeader - basic functionality"
     * group. For each input value we verify:
     * <ul>
     *   <li>The value returned by {@code getPresentationHeader()} matches the supplied header.</li>
     *   <li>Unrelated fields (fileHeader, fileFooter, presentationFooter) stay {@code null}.</li>
     *   <li>The {@code started} flag remains {@code false} (the layout has not been started).</li>
     * </ul>
     *
     * @param header   the header value passed to {@code setPresentationHeader}
     * @param expected the expected result of {@code getPresentationHeader()}
     */
    @ParameterizedTest(name = "{index}: header=''{0}'' → expected=''{1}''")
    @MethodSource("presentationHeaderProvider")
    void setPresentationHeader_basicFunctionality(String header, String expected) {
        // GIVEN – a fresh layout instance (already prepared by @BeforeEach)
        // WHEN
        layout.setPresentationHeader(header);
        // THEN – the presentationHeader must reflect the input
        assertEquals(expected, layout.getPresentationHeader(), "Presentation header should be set to the provided value");
        // AND – other fields must stay untouched
        assertNull(layout.getFileHeader(), "fileHeader must remain null after setting presentationHeader");
        assertNull(layout.getFileFooter(), "fileFooter must remain null after setting presentationHeader");
        assertNull(layout.getPresentationFooter(), "presentationFooter must remain null after setting presentationHeader");
        // AND – the layout must still be in the not‑started state
        assertFalse(layout.isStarted(), "Layout should not be started by setPresentationHeader");
    }
}
