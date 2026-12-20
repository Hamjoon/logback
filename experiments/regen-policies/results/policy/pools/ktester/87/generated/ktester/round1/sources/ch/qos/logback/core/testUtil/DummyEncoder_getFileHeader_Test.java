package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.DummyEncoder;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.CoreConstants;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

// kept from the template; no mocks are actually used
@ExtendWith(MockitoExtension.class)
class DummyEncoder_getFileHeader_Test {

    private DummyEncoder<Object> encoder;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh encoder before each test
        encoder = new DummyEncoder<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Cleanup the instance reference
        encoder = null;
    }

    private static Stream<Arguments> provideHeaderValues() {
        return Stream.of(// typical non‑empty header
        Arguments.of("Header line 1"), // empty string
        Arguments.of(""), // whitespace‑only string
        Arguments.of("   \t\n"));
    }

    @Test
    void getFileHeader_returnsNullWhenNotSet() {
        // given – a newly created encoder (already done in @BeforeEach)
        // when
        String header = encoder.getFileHeader();
        // then
        assertNull(header, "File header should be null when it has not been set");
    }

    @Test
    void getFileHeader_returnsValueAfterSetFileHeader() {
        // given
        String expectedHeader = "my-header";
        // when
        encoder.setFileHeader(expectedHeader);
        String actualHeader = encoder.getFileHeader();
        // then
        assertEquals(expectedHeader, actualHeader, "File header returned by getFileHeader() should match the value set via setFileHeader()");
    }

    @Test
    void getFileHeader_returnsNullWhenSetToNull() {
        // given – a non‑null header first to ensure the setter really clears the field
        encoder.setFileHeader("some-header");
        // when
        encoder.setFileHeader(null);
        String actualHeader = encoder.getFileHeader();
        // then
        assertNull(actualHeader, "File header should be null after being explicitly set to null");
    }

    @Test
    void getFileHeader_worksWithEncoderCreatedViaStringConstructor() {
        // given – the constructor with a custom initial value (the value itself is irrelevant for the header)
        DummyEncoder<Object> customEncoder = new DummyEncoder<>("custom-val");
        String expectedHeader = "custom-header";
        // when
        customEncoder.setFileHeader(expectedHeader);
        String actualHeader = customEncoder.getFileHeader();
        // then
        assertEquals(expectedHeader, actualHeader, "File header should be correctly stored and retrieved even when the encoder is created with the String constructor");
    }

    /**
     * Verify that the file header is independent from the file footer.
     */
    @Test
    void fileHeaderIndependenceFromFileFooter() {
        // given
        String header = "Header";
        String footer = "Footer";
        encoder.setFileHeader(header);
        encoder.setFileFooter(footer);
        // when
        String actualHeader = encoder.getFileHeader();
        // not part of the focal method but useful for sanity
        String actualFooter = encoder.getFileFooter();
        // then
        assertEquals(header, actualHeader, "File header should remain unchanged after setting file footer");
        assertEquals(footer, actualFooter, "File footer should be set correctly");
    }
}