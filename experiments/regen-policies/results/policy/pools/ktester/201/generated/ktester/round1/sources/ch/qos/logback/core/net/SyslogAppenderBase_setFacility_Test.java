package ch.qos.logback.core.net;

import java.net.SocketException;
import java.net.UnknownHostException;
import ch.qos.logback.core.Layout;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SyslogAppenderBase_setFacility_Test {

    private SyslogAppenderBase<String> appender;

    /**
     * Concrete test implementation of the abstract class.
     */
    private static class TestSyslogAppenderBase<E> extends SyslogAppenderBase<E> {

        @Override
        public Layout<E> buildLayout() {
            // not needed for these tests
            return null;
        }

        @Override
        public SyslogOutputStream createOutputStream() throws UnknownHostException, SocketException {
            // not needed for these tests
            return null;
        }

        @Override
        public int getSeverityForEvent(Object eventObject) {
            // not needed for these tests
            return 0;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        appender = new TestSyslogAppenderBase<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test (good practice for AppenderBase).
        if (appender != null && appender.isStarted()) {
            appender.stop();
        }
        appender = null;
    }

    /**
     * Provides arguments for {@link #setFacility_singleCall(String, String)}.
     *
     * Each {@code Arguments} consists of:
     * <ul>
     *   <li>the input string passed to {@code setFacility}</li>
     *   <li>the expected value returned by {@code getFacility}</li>
     * </ul>
     */
    private static Stream<Arguments> facilitySingleCallProvider() {
        return Stream.of(// normal string without surrounding whitespace
        Arguments.of("local0", "local0"), // string with leading and trailing spaces
        Arguments.of("  local0  ", "local0"), // string consisting only of whitespace
        Arguments.of("   ", ""), // empty string
        Arguments.of("", ""), // internal whitespace must be preserved
        Arguments.of("local 0", "local 0"), // leading tab and trailing newline are trimmed
        Arguments.of("\tlocal0\n", "local0"), // CRLF sequence at the end is trimmed
        Arguments.of("local0\r\n", "local0"), // non‑breaking space (U+00A0) is NOT trimmed by String.trim()
        Arguments.of("local0\u00A0", "local0\u00A0"));
    }

    @Test
    void setFacility_shouldStoreTrimmedValue() {
        // given
        String rawFacility = "  USER  ";
        // when
        appender.setFacility(rawFacility);
        // then
        assertEquals("USER", appender.getFacility(), "setFacility should trim leading/trailing whitespace");
    }

    @Test
    void setFacility_withNull_shouldResultInNullFacility() {
        // given
        String rawFacility = null;
        // when
        appender.setFacility(rawFacility);
        // then
        assertNull(appender.getFacility(), "setFacility should keep null value unchanged");
    }

    @Test
    void setFacility_withEmptyString_shouldStoreEmptyString() {
        // given
        String rawFacility = "   ";
        // when
        appender.setFacility(rawFacility);
        // then
        assertEquals("", appender.getFacility(), "setFacility should trim whitespace resulting in an empty string");
    }

    @ParameterizedTest(name = "[{index}] setFacility(''{0}'') → ''{1}''")
    @MethodSource("facilitySingleCallProvider")
    void setFacility_singleCall(String input, String expected) {
        // when
        appender.setFacility(input);
        // then
        assertEquals(expected, appender.getFacility(), () -> "Unexpected facility value for input: [" + input + "]");
    }

    @Test
    void setFacility_calledTwice_overwritesPreviousValue() {
        // first call
        appender.setFacility("first");
        // second call – should replace the previous value
        appender.setFacility("second");
        assertEquals("second", appender.getFacility(), "The second call to setFacility should overwrite the first value");
    }

    @Test
    void setFacility_withVeryLongString_storesFullValue() {
        // Build a long string (10 000 'a's) – well below the MAX_MESSAGE_SIZE_LIMIT
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 10_000; i++) {
            sb.append('a');
        }
        String longString = sb.toString();
        appender.setFacility(longString);
        assertEquals(longString, appender.getFacility(), "setFacility should store very long strings unchanged (except trimming)");
    }
}
