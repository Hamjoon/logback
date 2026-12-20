package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.Layout;

@ExtendWith(MockitoExtension.class)
class SyslogAppenderBase_setCharset_Test {

    private TestAppender appender;

    /**
     * Minimal concrete implementation of {@link SyslogAppenderBase}.
     */
    private static class TestAppender extends SyslogAppenderBase<Object> {

        @Override
        public Layout<Object> buildLayout() {
            // not needed for charset tests
            return null;
        }

        @Override
        public SyslogOutputStream createOutputStream() {
            // not needed for charset tests
            return null;
        }

        @Override
        public int getSeverityForEvent(Object eventObject) {
            // dummy value
            return 0;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        appender = new TestAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no leftover references.
        appender = null;
    }

    /**
     * Provides a stream of arguments for the {@code setCharset} group.
     * Each argument consists of:
     *   - the Charset to set (may be null)
     *   - the expected result of {@code getCharset()} after the call
     *   - a description used only for readability in the test name.
     */
    private static Stream<Arguments> charsetProvider() {
        return Stream.of(// non‑null standard charset
        Arguments.of(StandardCharsets.UTF_8, StandardCharsets.UTF_8, "UTF‑8 should be stored and returned"), // null clears the field
        Arguments.of(null, null, "null should clear the stored charset"), // overwrite with a different charset
        Arguments.of(StandardCharsets.ISO_8859_1, StandardCharsets.ISO_8859_1, "ISO‑8859‑1 overwrites previous value"));
    }

    /**
     * Provides a stream of arguments for the {@code setCharset_additional} group.
     */
    private static Stream<Arguments> additionalCharsetProvider() {
        return Stream.of(// non‑standard charset UTF‑16LE
        Arguments.of(Charset.forName("UTF-16LE"), Charset.forName("UTF-16LE"), "UTF‑16LE should be stored correctly"), // US‑ASCII charset
        Arguments.of(Charset.forName("US-ASCII"), Charset.forName("US-ASCII"), "US‑ASCII should be stored correctly"), // same instance repeated
        Arguments.of(StandardCharsets.UTF_8, StandardCharsets.UTF_8, "Repeated UTF‑8 should retain the same instance"), // another valid charset, ensure no exception
        Arguments.of(StandardCharsets.ISO_8859_1, StandardCharsets.ISO_8859_1, "ISO‑8859‑1 should be stored without throwing"));
    }

    @Test
    void setCharset_assignsProvidedCharset() {
        // GIVEN
        Charset expected = StandardCharsets.UTF_8;
        // WHEN
        appender.setCharset(expected);
        // THEN
        assertEquals(expected, appender.getCharset(), "The charset set via setCharset should be returned by getCharset");
    }

    @Test
    void setCharset_allowsNullCharset() {
        // GIVEN
        Charset expected = null;
        // WHEN
        appender.setCharset(expected);
        // THEN
        assertNull(appender.getCharset(), "Setting a null charset should result in getCharset returning null");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("charsetProvider")
    void setCharset_variousInputs(Charset input, Charset expected, String _description) {
        // GIVEN – optionally set a previous value to verify overwriting
        appender.setCharset(StandardCharsets.UTF_8);
        // WHEN
        appender.setCharset(input);
        // THEN
        assertEquals(expected, appender.getCharset(), "After setCharset(" + input + "), getCharset() should return the expected value");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("additionalCharsetProvider")
    void setCharset_additionalScenarios(Charset input, Charset expected, String _description) {
        // GIVEN – ensure a clean start for each iteration
        appender.setCharset(null);
        // WHEN
        // The method under test should never throw for a valid Charset
        assertDoesNotThrow(() -> appender.setCharset(input), "setCharset should not throw for a valid charset");
        // THEN
        Charset actual = appender.getCharset();
        assertEquals(expected, actual, "getCharset() should return the charset that was set");
        // For the "same instance" case we also verify reference equality
        if (input == StandardCharsets.UTF_8) {
            // set again and ensure the reference is unchanged
            appender.setCharset(input);
            assertSame(input, appender.getCharset(), "Repeated setting of the same charset should keep the same reference");
        }
    }
}