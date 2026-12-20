package ch.qos.logback.core.testUtil;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.CoreConstants;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class DummyEncoder_getFileFooter_Test {

    private DummyEncoder<String> encoder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh encoder instance before each test
        encoder = new DummyEncoder<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no state leaks between tests
        encoder = null;
    }

    @Test
    void getFileFooter_ShouldReturnNullWhenNotSet() {
        // given – encoder created in @BeforeEach, no footer set
        // when
        String footer = encoder.getFileFooter();
        // then
        assertNull(footer, "File footer should be null when not explicitly set");
    }

    @Test
    void getFileFooter_ShouldReturnValueAfterSet() {
        // given
        String expectedFooter = "myFooter" + CoreConstants.LINE_SEPARATOR;
        encoder.setFileFooter(expectedFooter);
        // when
        String actualFooter = encoder.getFileFooter();
        // then
        assertEquals(expectedFooter, actualFooter, "File footer returned by getFileFooter() must match the value set via setFileFooter()");
    }

    @Test
    void getFileFooter_ShouldReturnNullWhenExplicitlySetToNull() {
        // given
        encoder.setFileFooter(null);
        // when
        String footer = encoder.getFileFooter();
        // then
        assertNull(footer, "File footer should be null after being set to null");
    }

    /**
     * Setting the footer to an empty string should be reflected verbatim.
     */
    @Test
    void getFileFooter_ShouldReturnEmptyStringWhenSetToEmpty() {
        // given
        String expectedFooter = "";
        encoder.setFileFooter(expectedFooter);
        // when
        String actualFooter = encoder.getFileFooter();
        // then
        assertEquals(expectedFooter, actualFooter, "File footer should return an empty string when set to \"\"");
    }
}