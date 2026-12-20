package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class OnFileStatusListener_setFilename_Test {

    private OnFileStatusListener listener;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test
        listener = new OnFileStatusListener();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no state leaks between tests
        listener = null;
    }

    /**
     * Supplies a variety of filename strings, including {@code null}.
     */
    private static Stream<Arguments> provideFilenames() {
        return Stream.of(// typical
        Arguments.of("application.log"), // empty string
        Arguments.of(""), // whitespace only
        Arguments.of("   "), // Unicode characters
        Arguments.of("log_№_✓.txt"), // path separators
        Arguments.of("path/to/file.log"));
    }

    @Test
    void setFilename_assignsFilenameCorrectly() {
        // given
        String expectedFilename = "application.log";
        // when
        listener.setFilename(expectedFilename);
        // then
        assertEquals(expectedFilename, listener.getFilename(), "The filename should be stored and returned by getFilename()");
    }

    @Test
    void setFilename_overwritesPreviousValue() {
        // given
        listener.setFilename("first.log");
        String newFilename = "second.log";
        // when
        listener.setFilename(newFilename);
        // then
        assertEquals(newFilename, listener.getFilename(), "Calling setFilename a second time should replace the previous value");
    }

    /**
     * Verifies that {@code setFilename} stores the supplied value
     * and that {@code getFilename} returns exactly the same value.
     *
     * The test data includes typical, empty, whitespace, Unicode,
     * and path‑containing strings.
     */
    @ParameterizedTest(name = "[{index}] setFilename({0}) → getFilename() = {0}")
    @MethodSource("provideFilenames")
    void setFilename_assignsAndReturns(String input) {
        // when
        listener.setFilename(input);
        // then
        assertEquals(input, listener.getFilename(), "The getter should return the exact value passed to setFilename()");
    }

    /**
     * Separate test for the {@code null} case because {@code null}
     * cannot be expressed directly in {@code @MethodSource} arguments
     * without using {@code Arguments.of((Object) null)}.
     */
    @Test
    void setFilename_acceptsNull() {
        // when
        listener.setFilename(null);
        // then
        assertNull(listener.getFilename(), "When null is supplied, getFilename() should return null");
    }

    @Test
    void setFilename_sameValueTwice_hasNoSideEffect() {
        // given
        String filename = "repeat.log";
        listener.setFilename(filename);
        // when
        // same value again
        listener.setFilename(filename);
        // then
        assertEquals(filename, listener.getFilename(), "Setting the same filename twice should leave the value unchanged");
    }

    @Test
    void setFilename_handlesVeryLongString() {
        // given: a string of 10,000 'a' characters
        int length = 10_000;
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append('a');
        }
        String longFilename = sb.toString();
        // when
        listener.setFilename(longFilename);
        // then
        assertEquals(longFilename, listener.getFilename(), "The listener should store and return a very long filename without truncation");
        assertEquals(length, listener.getFilename().length(), "The length of the stored filename should match the input length");
    }
}