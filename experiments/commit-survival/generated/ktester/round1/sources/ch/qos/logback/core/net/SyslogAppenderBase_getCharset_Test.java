package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import ch.qos.logback.core.Layout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SyslogAppenderBase_getCharset_Test {

    /**
     * The appender instance under test.
     */
    private SyslogAppenderBase<Object> appender;

    /**
     * Mock layout – required for {@code start()} to succeed.
     */
    @Mock
    private Layout<Object> mockLayout;

    /**
     * Mock {@link SyslogOutputStream} – {@code start()} accesses several methods on this
     * instance (e.g. {@code getSendBufferSize()}). Providing a mock prevents a
     * {@code NullPointerException} when the abstract {@code createOutputStream()}
     * method is called.
     */
    @Mock
    private SyslogOutputStream mockSos;

    @BeforeEach
    void setupBeforeEach() {
        // Stub the methods that {@link SyslogAppenderBase#start()} may call.
        // (the concrete SyslogAppenderBase implementation only needs a non‑null
        //  SyslogOutputStream; other methods can stay with default behaviour)
        // when(mockSos.getSendBufferSize()).thenReturn(0);
        // Create a concrete instance of the abstract class.
        appender = new SyslogAppenderBase<Object>() {

            @Override
            public Layout<Object> buildLayout() {
                // Not needed for charset tests.
                return null;
            }

            @Override
            public SyslogOutputStream createOutputStream() {
                // Return the mocked output stream so that {@code start()} does not NPE.
                return mockSos;
            }

            @Override
            public int getSeverityForEvent(Object eventObject) {
                // Not needed for charset tests.
                return 0;
            }
        };
        // Provide a layout so that start() does not reject the appender.
        appender.setLayout(mockLayout);
        // The default SyslogAppenderBase implementation also requires a host and a port.
        // Supplying sensible defaults makes {@code start()} succeed in the tests that
        // depend on a started appender.
        appender.setSyslogHost("localhost");
        appender.setPort(514);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side‑effects.
        if (appender != null && appender.isStarted()) {
            appender.stop();
        }
    }

    private static Stream<Arguments> charsetSetViaSetterProvider() {
        return Stream.of(Arguments.of(StandardCharsets.UTF_8, StandardCharsets.UTF_8), Arguments.of(StandardCharsets.ISO_8859_1, StandardCharsets.ISO_8859_1), Arguments.of(null, null));
    }

    private static Stream<Arguments> multipleSetCharsetProvider() {
        return Stream.of(// ISO_8859_1 then UTF_8 → last wins (UTF_8)
        Arguments.of(new Charset[] { StandardCharsets.ISO_8859_1, StandardCharsets.UTF_8 }, StandardCharsets.UTF_8), // US_ASCII then null → null wins
        Arguments.of(new Charset[] { StandardCharsets.US_ASCII, null }, null));
    }

    @Test
    void charsetIsNullByDefault() {
        // GIVEN – a freshly created appender (setup in @BeforeEach)
        // WHEN
        Charset result = appender.getCharset();
        // THEN
        assertNull(result, "Charset should be null before it is set");
    }

    @Test
    void getCharsetReturnsPreviouslySetCharset() {
        // GIVEN
        Charset expected = StandardCharsets.UTF_8;
        appender.setCharset(expected);
        // WHEN
        Charset actual = appender.getCharset();
        // THEN
        assertEquals(expected, actual, "getCharset() should return the charset that was set");
    }

    @Test
    void getCharsetCanBeChangedAfterInitialSet() {
        // GIVEN
        Charset first = StandardCharsets.ISO_8859_1;
        Charset second = StandardCharsets.UTF_16;
        appender.setCharset(first);
        assertEquals(first, appender.getCharset(), "Initial charset should be set correctly");
        // WHEN
        appender.setCharset(second);
        // THEN
        assertEquals(second, appender.getCharset(), "Charset should reflect the most recent set value");
    }

    // ---------- Group: Charset set via setCharset() ----------
    @ParameterizedTest(name = "{index}: setCharset({0}) → expect {1}")
    @MethodSource("charsetSetViaSetterProvider")
    void charsetSetViaSetter(Charset toSet, Charset expected) {
        // GIVEN
        appender.setCharset(toSet);
        // WHEN
        Charset actual = appender.getCharset();
        // THEN
        assertEquals(expected, actual, () -> "After setCharset(" + toSet + "), getCharset() should return " + expected);
    }

    // ---------- Group: Charset immutability after start/stop ----------
    @Test
    void charsetRemainsAfterStartAndStop() {
        // GIVEN
        Charset expected = StandardCharsets.US_ASCII;
        appender.setCharset(expected);
        // start() needs a layout – already set in @BeforeEach
        appender.start();
        assertTrue(appender.isStarted(), "Appender should be started");
        // WHEN
        appender.stop();
        // THEN
        assertEquals(expected, appender.getCharset(), "Charset should remain unchanged after start() and stop()");
    }

    // ---------- Group: Multiple setCharset calls ----------
    @ParameterizedTest(name = "{index}: sequence {0} → expect {1}")
    @MethodSource("multipleSetCharsetProvider")
    void multipleSetCharsetCalls(Charset[] sequence, Charset expected) {
        // GIVEN
        for (Charset cs : sequence) {
            appender.setCharset(cs);
        }
        // WHEN
        Charset actual = appender.getCharset();
        // THEN
        assertEquals(expected, actual, () -> "After sequence " + java.util.Arrays.toString(sequence) + " the charset should be " + expected);
    }

    // ---------- Group: Set charset after start ----------
    @Test
    void setCharsetAfterStart() {
        // GIVEN
        // start with no charset configured
        appender.start();
        assertTrue(appender.isStarted(), "Appender should be started");
        // WHEN
        appender.setCharset(StandardCharsets.UTF_16);
        // THEN
        assertEquals(StandardCharsets.UTF_16, appender.getCharset(), "Charset set after start() must be reflected by getCharset()");
    }

    // ---------- Group: Set charset after stop ----------
    @Test
    void setCharsetAfterStop() {
        // GIVEN
        appender.start();
        assertTrue(appender.isStarted(), "Appender should be started");
        appender.stop();
        assertFalse(appender.isStarted(), "Appender should be stopped");
        // WHEN
        appender.setCharset(StandardCharsets.ISO_8859_1);
        // THEN
        assertEquals(StandardCharsets.ISO_8859_1, appender.getCharset(), "Charset set after stop() must be reflected by getCharset()");
    }

    // ---------- Group: Charset reference equality ----------
    @Test
    void charsetReferenceEquality() {
        // GIVEN
        // distinct object from StandardCharsets.UTF_8
        Charset custom = Charset.forName("UTF-8");
        appender.setCharset(custom);
        // WHEN
        Charset result = appender.getCharset();
        // THEN
        assertSame(custom, result, "getCharset() must return the exact same instance that was provided to setCharset()");
    }

    // ---------- Group: Charset unchanged by unrelated setters ----------
    @Test
    void charsetUnaffectedByOtherSetters() {
        // GIVEN
        appender.setCharset(StandardCharsets.US_ASCII);
        // Invoke unrelated setters
        appender.setFacility("LOCAL0");
        appender.setSyslogHost("localhost");
        appender.setPort(514);
        appender.setSuffixPattern("%msg");
        // already set, but call again for completeness
        appender.setLayout(mockLayout);
        // WHEN
        Charset result = appender.getCharset();
        // THEN
        assertEquals(StandardCharsets.US_ASCII, result, "Unrelated setter calls must not modify the stored charset");
    }

    // ---------- Group: Default charset after explicit null set ----------
    @Test
    void defaultCharsetAfterExplicitNullSet() {
        // GIVEN
        // explicit null on a fresh instance
        appender.setCharset(null);
        // WHEN
        Charset result = appender.getCharset();
        // THEN
        assertNull(result, "Charset should remain null after an explicit setCharset(null) on a fresh appender");
    }
}
