package ch.qos.logback.core.testUtil;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class DummyEncoder_getFileHeader_Test {

    private DummyEncoder<String> encoder;

    @BeforeEach
    void setupBeforeEach() {
        // Use the no‑arg constructor for a clean instance before each test
        encoder = new DummyEncoder<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse
        encoder = null;
    }

    /**
     * Supplies the different header values used by {@link #shouldReflectVariousHeaderValues}.
     *
     * @return a stream of arguments: (headerToSet, expectedHeader)
     */
    static Stream<Arguments> headerProvider() {
        return Stream.of(// Empty string case
        arguments("", ""), // Multi‑line header case – note that the line‑separator used in the
        // DummyEncoder constant is CoreConstants.LINE_SEPARATOR which on most
        // platforms is "\n". We mimic the same behaviour here.
        arguments("HeaderLine1\nHeaderLine2", "HeaderLine1\nHeaderLine2"));
    }

    @Test
    @DisplayName("getFileHeader() returns null when not set")
    void shouldReturnNullWhenHeaderNotSet() {
        // given – encoder created in @BeforeEach, no header set
        // when
        String header = encoder.getFileHeader();
        // then
        assertNull(header, "Expected file header to be null when it has not been set");
    }

    @Test
    @DisplayName("getFileHeader() returns the value set via setFileHeader")
    void shouldReturnHeaderAfterSettingIt() {
        // given
        String expectedHeader = "MyHeader";
        encoder.setFileHeader(expectedHeader);
        // when
        String actualHeader = encoder.getFileHeader();
        // then
        assertEquals(expectedHeader, actualHeader, "getFileHeader() should return the value previously set with setFileHeader()");
    }

    @Test
    @DisplayName("getFileHeader() returns null after setting header to null")
    void shouldReturnNullWhenHeaderSetToNull() {
        // given
        encoder.setFileHeader(null);
        // when
        String header = encoder.getFileHeader();
        // then
        assertNull(header, "Setting file header to null should result in getFileHeader() returning null");
    }

    /**
     * Parameterised test that verifies {@link DummyEncoder#getFileHeader()} correctly
     * returns the exact string that was supplied to {@link DummyEncoder#setFileHeader(String)}.
     *
     * The test data includes:
     * <ul>
     *   <li>Empty string</li>
     *   <li>Multi‑line string containing a line‑separator</li>
     * </ul>
     */
    @ParameterizedTest(name = "[{index}] setFileHeader(''{0}'') → getFileHeader() = ''{1}''")
    @MethodSource("headerProvider")
    @DisplayName("getFileHeader() reflects various header values")
    void shouldReflectVariousHeaderValues(String headerToSet, String expectedHeader) {
        // given
        encoder.setFileHeader(headerToSet);
        // when
        String actualHeader = encoder.getFileHeader();
        // then
        assertEquals(expectedHeader, actualHeader, () -> "Expected getFileHeader() to return the header that was set");
    }
}