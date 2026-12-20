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
import ch.qos.logback.core.Layout;

@ExtendWith(MockitoExtension.class)
class SyslogAppenderBase_getCharset_Test {

    private TestSyslogAppender appender;

    /**
     * Concrete subclass used only for testing the protected API.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<Object> {

        @Override
        public Layout<Object> buildLayout() {
            // not needed for charset tests
            return null;
        }

        /**
         * Provide a dummy {@link SyslogOutputStream}.  Only {@code getSendBufferSize},
         * {@code write} and {@code close} are required for the base class logic.
         */
//         @Override
//         public SyslogOutputStream createOutputStream() {
//             // SyslogOutputStream requires a host and a port in its constructor.
//             // We supply dummy values because the stream is never actually used in these tests.
//             return new SyslogOutputStream("localhost", 0) {
// 
//                 @Override
//                 public int getSendBufferSize() {
//                     // arbitrary non‑negative value – the actual size is irrelevant for the tests
//                     return 0;
//                 }
// 
//                 @Override
//                 public void write(int b) {
//                     // no‑op – we never actually write anything in the charset tests
//                 }
// 
//                 @Override
//                 public void write(byte[] b, int off, int len) {
//                     // no‑op
//                 }
// 
//                 @Override
//                 public void close() {
//                     // no‑op
//                 }
//             };
//         }

        @Override
        public int getSeverityForEvent(Object eventObject) {
            // dummy implementation
            return 0;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestSyslogAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side‑effects
        if (appender != null) {
            appender.stop();
        }
    }

    private static Stream<Arguments> setAndGetCharsetProvider() {
        return Stream.of(// StandardCharsets.UTF_8
        Arguments.of(StandardCharsets.UTF_8, StandardCharsets.UTF_8), // StandardCharsets.ISO_8859_1
        Arguments.of(StandardCharsets.ISO_8859_1, StandardCharsets.ISO_8859_1), // null value
        Arguments.of(null, null), // identity verification case
        Arguments.of(StandardCharsets.UTF_8, "sameInstance"));
    }

    private static Stream<Arguments> charsetAfterLifecycleProvider() {
        return Stream.of(// after start()
        Arguments.of(StandardCharsets.US_ASCII, true, false, StandardCharsets.US_ASCII), // after stop()
        Arguments.of(StandardCharsets.UTF_16, false, true, StandardCharsets.UTF_16));
    }

    private static Stream<Arguments> multipleCharsetSettingsProvider() {
        return Stream.of(// UTF-8 → ISO-8859-1 → UTF-16  => UTF-16
        Arguments.of(new Charset[] { StandardCharsets.UTF_8, StandardCharsets.ISO_8859_1, StandardCharsets.UTF_16 }, StandardCharsets.UTF_16), // UTF-8 → null => null
        Arguments.of(new Charset[] { StandardCharsets.UTF_8, null }, null));
    }

    private static Stream<Arguments> setAfterLifecycleProvider() {
        return Stream.of(// set before start
        Arguments.of(new Object[] { StandardCharsets.US_ASCII, "start" }, StandardCharsets.US_ASCII), // set after start
        Arguments.of(new Object[] { "start", StandardCharsets.UTF_8 }, StandardCharsets.UTF_8), // set after stop
        Arguments.of(new Object[] { "stop", StandardCharsets.ISO_8859_1 }, StandardCharsets.ISO_8859_1));
    }

    @Test
    @DisplayName("getCharset() returns null when no charset has been set")
    void getCharsetReturnsNullByDefault() {
        Assertions.assertNull(appender.getCharset(), "Expected charset to be null before any explicit configuration");
    }

    @Test
    @DisplayName("getCharset() returns the charset that was set via setCharset()")
    void getCharsetReturnsConfiguredValue() {
        Charset expected = StandardCharsets.UTF_8;
        appender.setCharset(expected);
        Charset actual = appender.getCharset();
        Assertions.assertEquals(expected, actual, "The charset returned by getCharset() should match the one set via setCharset()");
    }

    @Test
    @DisplayName("setCharset(null) resets the charset to null")
    void setCharsetToNullResetsValue() {
        appender.setCharset(StandardCharsets.ISO_8859_1);
        Assertions.assertNotNull(appender.getCharset(), "Pre‑condition failed: charset should be non‑null");
        appender.setCharset(null);
        Assertions.assertNull(appender.getCharset(), "After setting charset to null, getCharset() should return null");
    }

    /* -------------------------------------------------------------
     *  Group: Default charset behavior
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("Default charset behavior – getCharset() returns null when no charset has been set")
    void defaultCharsetBehavior() {
        Assertions.assertNull(appender.getCharset(), "Expected charset to be null before any explicit configuration");
    }

    /* -------------------------------------------------------------
     *  Group: Set and get charset
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: setCharset({0}) → expected {1}")
    @MethodSource("setAndGetCharsetProvider")
    @DisplayName("Set and get charset – verify getter reflects the value supplied to setter")
    void setAndGetCharset(Charset input, Object expected) {
        appender.setCharset(input);
        Charset actual = appender.getCharset();
        if ("sameInstance".equals(expected)) {
            Assertions.assertSame(input, actual, "getCharset() must return the exact same instance that was set");
        } else {
            Assertions.assertEquals(expected, actual, "getCharset() should match the value supplied to setCharset()");
        }
    }

    /* -------------------------------------------------------------
     *  Group: Charset after start/stop lifecycle
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: setCharset({0}), start={1}, stop={2} → expected {3}")
    @MethodSource("charsetAfterLifecycleProvider")
    @DisplayName("Charset after start/stop lifecycle – start/stop must not modify stored charset")
    void charsetAfterLifecycle(Charset charsetToSet, boolean callStart, boolean callStop, Charset expected) {
        appender.setCharset(charsetToSet);
        if (callStart) {
            appender.start();
        }
        if (callStop) {
            appender.stop();
        }
        Assertions.assertEquals(expected, appender.getCharset(), "Charset after lifecycle calls should remain unchanged");
    }

    /* -------------------------------------------------------------
     *  Group: Multiple charset settings
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: sequence {0} → expected {1}")
    @MethodSource("multipleCharsetSettingsProvider")
    @DisplayName("Multiple charset settings – last call wins, null resets")
    void multipleCharsetSettings(Charset[] sequence, Charset expected) {
        for (Charset cs : sequence) {
            appender.setCharset(cs);
        }
        Assertions.assertEquals(expected, appender.getCharset(), "After applying the sequence, getCharset() should return the last effective value");
    }

    /* -------------------------------------------------------------
     *  Group: Set charset after lifecycle events
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: ops {0} → expected {1}")
    @MethodSource("setAfterLifecycleProvider")
    @DisplayName("Set charset after lifecycle events – start/stop should not prevent later changes")
    void setCharsetAfterLifecycle(Object[] ops, Charset expected) {
        for (Object op : ops) {
            if (op instanceof Charset) {
                appender.setCharset((Charset) op);
            } else if ("start".equals(op)) {
                appender.start();
            } else if ("stop".equals(op)) {
                appender.stop();
            }
        }
        Assertions.assertEquals(expected, appender.getCharset(), "Charset after the defined operation sequence should match the expected value");
    }

    /* -------------------------------------------------------------
     *  Group: Charset independence from other properties
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("Changing other configuration properties does not affect stored charset")
    void charsetIndependenceFromOtherProperties() {
        appender.setCharset(StandardCharsets.UTF_8);
        appender.setFacility("LOCAL0");
        appender.setSyslogHost("localhost");
        appender.setPort(514);
        appender.setSuffixPattern("%msg%n");
        Assertions.assertEquals(StandardCharsets.UTF_8, appender.getCharset(), "Charset should remain unchanged after modifying unrelated properties");
    }

    /* -------------------------------------------------------------
     *  Group: Custom charset handling
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("Custom charset handling – arbitrary Charset instances are accepted")
    void customCharsetHandling() {
        Charset custom = Charset.forName("UTF-16LE");
        appender.setCharset(custom);
        Assertions.assertEquals(custom, appender.getCharset(), "The custom charset should be returned unchanged by getCharset()");
    }

    /* -------------------------------------------------------------
     *  Group: Identity verification of returned charset
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("Identity verification – getCharset() returns the exact same instance set")
    void identityVerificationOfReturnedCharset() {
        Charset utf8 = StandardCharsets.UTF_8;
        appender.setCharset(utf8);
        Assertions.assertSame(utf8, appender.getCharset(), "getCharset() must return the exact same Charset instance that was supplied");
    }
}