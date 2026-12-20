package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class LayoutBase_getFileHeader_Test {

    /**
     * Instance under test – created fresh for each test method.
     */
    private LayoutBase<Object> layout;

    /**
     * Minimal concrete subclass of {@link LayoutBase} used for testing.
     */
    private static class DummyLayout extends LayoutBase<Object> {

        /**
         * No‑op layout implementation – not used in these tests.
         */
        @Override
        public String doLayout(Object event) {
            return "";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a new dummy layout before each test to guarantee isolation.
        layout = new DummyLayout();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference; helps the GC in larger test suites.
        layout = null;
    }

    /**
     * Supplies the different header strings required by the parameterized test.
     */
    private static Stream<String> headerProvider() {
        return Stream.of(// empty string
        "", // long header (>150 chars)
        "Lorem ipsum dolor sit amet, consectetur adipiscing elit. Sed do eiusmod tempor incididunt ut labore et dolore magna aliqua. Ut enim ad minim veniam, quis nostrud exercitation.", // special characters
        "!@#$%^&*()_+|~=`{}[]:\";'<>?,./");
    }

    /**
     * Verifies that {@code getFileHeader()} returns {@code null} when no header
     * has been set.
     */
    @Test
    void getFileHeader_ShouldReturnNull_WhenHeaderNotSet() {
        // given – a freshly created layout (no header set)
        // when
        String result = layout.getFileHeader();
        // then
        assertNull(result, "Expected fileHeader to be null when not set");
    }

    /**
     * Verifies that {@code getFileHeader()} returns the exact value previously
     * supplied via {@code setFileHeader(String)}.
     */
    @Test
    void getFileHeader_ShouldReturnValue_SetViaSetter() {
        // given
        String expectedHeader = "my-header";
        layout.setFileHeader(expectedHeader);
        // when
        String actualHeader = layout.getFileHeader();
        // then
        assertEquals(expectedHeader, actualHeader, "getFileHeader() should return the value set by setFileHeader()");
    }

    /**
     * Parameterized test that checks various header contents (empty, long,
     * special characters) are returned unchanged by {@code getFileHeader()}.
     *
     * @param header the header string to set and later retrieve
     */
    @ParameterizedTest(name = "[{index}] header=\"{0}\"")
    @MethodSource("headerProvider")
    void getFileHeader_ShouldReturnExactString_ForVariousInputs(String header) {
        // given
        layout.setFileHeader(header);
        // when
        String result = layout.getFileHeader();
        // then
        assertEquals(header, result, "The retrieved header must match the one that was set");
    }

    /**
     * Ensures that calling {@code start()} does not modify a previously set
     * {@code fileHeader}.
     */
    @Test
    void getFileHeader_ShouldRemainUnchanged_AfterStart() {
        // given
        String expected = "HeaderAfterStart";
        layout.setFileHeader(expected);
        // when
        // start may change internal state but must not touch fileHeader
        layout.start();
        String actual = layout.getFileHeader();
        // then
        assertEquals(expected, actual, "fileHeader must stay unchanged after start()");
    }

    /**
     * Ensures that calling {@code stop()} does not modify a previously set
     * {@code fileHeader}.
     */
    @Test
    void getFileHeader_ShouldRemainUnchanged_AfterStop() {
        // given
        String expected = "HeaderAfterStop";
        layout.setFileHeader(expected);
        // when
        // stop may change internal state but must not touch fileHeader
        layout.stop();
        String actual = layout.getFileHeader();
        // then
        assertEquals(expected, actual, "fileHeader must stay unchanged after stop()");
    }
}