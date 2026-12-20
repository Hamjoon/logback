package ch.qos.logback.core.testUtil;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class DummyEncoder_getFileFooter_Test {

    private DummyEncoder<String> encoder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh encoder instance for each test
        encoder = new DummyEncoder<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse
        encoder = null;
    }

    /**
     * Supplies footer values together with the expected result.
     * The expected result is the same as the supplied value because
     * {@code getFileFooter()} simply returns the field value.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> footerProvider() {
        return Stream.of(// default case – no footer set (handled by a separate test above)
        org.junit.jupiter.params.provider.Arguments.of(null, null, "When a new DummyEncoder instance is created and no footer is set, getFileFooter() should return null."), // multi‑line footer
        org.junit.jupiter.params.provider.Arguments.of("MyFooterLine1\nMyFooterLine2", "MyFooterLine1\nMyFooterLine2", "After calling setFileFooter(\"MyFooterLine1\\nMyFooterLine2\"), getFileFooter() must return the exact string that was supplied."), // empty string footer
        org.junit.jupiter.params.provider.Arguments.of("", "", "Setting an empty string as the footer with setFileFooter(\"\") should cause getFileFooter() to return an empty string, not null."), // explicit null
        org.junit.jupiter.params.provider.Arguments.of(null, null, "Explicitly setting the footer to null via setFileFooter(null) should result in getFileFooter() returning null."));
    }

    @Test
    void getFileFooter_ShouldReturnNull_WhenNotSet() {
        // given – encoder created in @BeforeEach
        // when
        String footer = encoder.getFileFooter();
        // then
        assertNull(footer, "File footer should be null when it has not been set");
    }

    @Test
    void getFileFooter_ShouldReturnValue_AfterSetFileFooter() {
        // given
        String expectedFooter = "myFooter";
        // when
        encoder.setFileFooter(expectedFooter);
        String actualFooter = encoder.getFileFooter();
        // then
        assertEquals(expectedFooter, actualFooter, "File footer returned by getFileFooter() must match the value set via setFileFooter()");
    }

    @Test
    void getFileFooter_ShouldReflectLatestValue_WhenChangedMultipleTimes() {
        // given
        encoder.setFileFooter("first");
        assertEquals("first", encoder.getFileFooter());
        // when
        encoder.setFileFooter("second");
        // then
        assertEquals("second", encoder.getFileFooter(), "File footer should reflect the most recent value set");
    }

    @Test
    void setFileFooter_ShouldNotAffectFileHeader() {
        // given
        String header = "myHeader";
        String footer = "myFooter";
        encoder.setFileHeader(header);
        // when
        encoder.setFileFooter(footer);
        // then
        assertEquals(header, encoder.getFileHeader(), "Setting file footer must not modify the file header");
        assertEquals(footer, encoder.getFileFooter(), "File footer must be the value that was set");
    }

    @Test
    void setFileFooter_ShouldAcceptNullValue() {
        // given
        encoder.setFileFooter(null);
        // when
        String footer = encoder.getFileFooter();
        // then
        assertNull(footer, "File footer should be null when set to null");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("footerProvider")
    void getFileFooter_ParameterizedScenarios(String inputFooter, String expectedFooter, String description) {
        // given – a fresh encoder (created in @BeforeEach)
        if (inputFooter != null) {
            encoder.setFileFooter(inputFooter);
        } else {
            // Explicitly set to null to exercise the setter path
            encoder.setFileFooter(null);
        }
        // when
        String actualFooter = encoder.getFileFooter();
        // then
        assertEquals(expectedFooter, actualFooter, description);
    }
}
