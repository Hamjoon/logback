package ch.qos.logback.core.net;

import java.nio.charset.Charset;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.junit.jupiter.api.extension.ExtendWith;
import java.nio.ByteBuffer;
import ch.qos.logback.core.Layout;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.CharBuffer;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CharsetEncoder;
import java.nio.charset.CoderResult;

@ExtendWith(MockitoExtension.class)
class SyslogAppenderBase_setCharset_Test {

    private TestSyslogAppender appender;

    /**
     * Concrete subclass used only for testing the base class behaviour.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<Object> {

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
        appender = new TestSyslogAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference; helps GC in larger suites.
        appender = null;
    }

    private static Stream<Arguments> provideSimpleCharsetAssignments() {
        return Stream.of(Arguments.of(StandardCharsets.UTF_8, StandardCharsets.UTF_8), Arguments.of(null, null), Arguments.of(StandardCharsets.ISO_8859_1, StandardCharsets.ISO_8859_1));
    }

    private static Stream<Charset> provideIdentityCharsets() {
        return Stream.of(Charset.forName("UTF-8"), Charset.forName("US-ASCII"));
    }

    private static Stream<Arguments> provideSequentialUpdates() {
        return Stream.of(// UTF‑8 then ISO‑8859‑1 → expect ISO‑8859‑1
        Arguments.of(List.of(StandardCharsets.UTF_8, StandardCharsets.ISO_8859_1), StandardCharsets.ISO_8859_1), // null then UTF‑16LE → expect UTF‑16LE
        Arguments.of(List.of(null, Charset.forName("UTF-16LE")), Charset.forName("UTF-16LE")), // US‑ASCII then null → expect null
        Arguments.of(List.of(StandardCharsets.US_ASCII, null), null));
    }

    @Test
    void testSetCharset_assignsProvidedCharset() {
        // GIVEN
        Charset utf8 = Charset.forName("UTF-8");
        // pre‑condition: charset is initially null
        assertNull(appender.getCharset(), "Initial charset should be null");
        // WHEN
        appender.setCharset(utf8);
        // THEN
        assertEquals(utf8, appender.getCharset(), "Charset set via setCharset should be returned by getCharset");
    }

    @Test
    void testSetCharset_allowsNull() {
        // GIVEN
        Charset iso = Charset.forName("ISO-8859-1");
        appender.setCharset(iso);
        assertEquals(iso, appender.getCharset(), "Pre‑condition check");
        // WHEN
        appender.setCharset(null);
        // THEN
        assertNull(appender.getCharset(), "Setting charset to null should result in a null charset");
    }

    @ParameterizedTest(name = "[{index}] setCharset({0}) stores same instance")
    @MethodSource("provideIdentityCharsets")
    void testSetCharset_identity(Charset input) {
        // WHEN
        appender.setCharset(input);
        // THEN – the stored reference must be exactly the same object we passed
        assertSame(input, appender.getCharset(), "The getter must return the exact same Charset instance that was supplied");
    }

    @ParameterizedTest(name = "[{index}] setCharset sequentially → final {2}")
    @MethodSource("provideSequentialUpdates")
    void testSetCharset_sequentialUpdates(List<Charset> inputs, Charset expectedFinal) {
        // Apply each charset in order
        for (Charset cs : inputs) {
            appender.setCharset(cs);
        }
        // Verify that only the last call determines the stored value
        assertEquals(expectedFinal, appender.getCharset(), "After sequential calls, the final charset should match the last supplied value");
    }

    @Test
    void testSetCharset_customCharset() {
        // GIVEN – a minimal user‑defined Charset implementation
        Charset custom = new Charset("X-TEST", new String[] {}) {

            @Override
            public boolean contains(Charset cs) {
                return false;
            }

            @Override
            public CharsetEncoder newEncoder() {
                // The encoder is never used in these tests; a stub is sufficient.
                return new CharsetEncoder(this, 1, 1) {

                    @Override
                    protected CoderResult encodeLoop(CharBuffer in, ByteBuffer out) {
                        return CoderResult.UNDERFLOW;
                    }
                };
            }

            @Override
            public CharsetDecoder newDecoder() {
                // The decoder is never used in these tests; a stub is sufficient.
                return new CharsetDecoder(this, 1, 1) {

                    @Override
                    protected CoderResult decodeLoop(ByteBuffer in, CharBuffer out) {
                        return CoderResult.UNDERFLOW;
                    }
                };
            }
        };
        // WHEN
        appender.setCharset(custom);
        // THEN – the stored charset must be the custom instance, and its name must match.
        assertNotNull(appender.getCharset(), "Custom charset should be stored, not null");
        assertSame(custom, appender.getCharset(), "The getter must return the exact custom Charset instance supplied");
        assertEquals("X-TEST", appender.getCharset().name(), "Custom charset name should be preserved");
    }

    @Test
    void testSetCharset_assignsProvidedCharset_explicit() {
        // GIVEN
        Charset utf8 = Charset.forName("UTF-8");
        // pre‑condition: charset is initially null
        assertNull(appender.getCharset(), "Initial charset should be null");
        // WHEN
        appender.setCharset(utf8);
        // THEN
        assertEquals(utf8, appender.getCharset(), "Charset set via setCharset should be returned by getCharset");
    }

    @Test
    void testSetCharset_allowsNull_explicit() {
        // GIVEN
        Charset iso = Charset.forName("ISO-8859-1");
        appender.setCharset(iso);
        assertEquals(iso, appender.getCharset(), "Pre‑condition check");
        // WHEN
        appender.setCharset(null);
        // THEN
        assertNull(appender.getCharset(), "Setting charset to null should result in a null charset");
    }
}
