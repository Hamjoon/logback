package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import ch.qos.logback.core.Layout;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SyslogAppenderBase_getCharset_Test {

    private TestSyslogAppender<Object> appender;

    /**
     * Minimal concrete implementation of the abstract class.
     */
    private static class TestSyslogAppender<E> extends SyslogAppenderBase<E> {

        @Override
        public Layout<E> buildLayout() {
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
        appender = new TestSyslogAppender<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side‑effects.
        if (appender != null) {
            appender.stop();
        }
    }

    @Test
    void getCharset_returnsNullWhenNotSet() {
        // Given: a freshly created appender with no charset configured.
        // When:
        Charset charset = appender.getCharset();
        // Then:
        assertNull(charset, "Charset should be null if not explicitly set");
    }

    @Test
    void getCharset_returnsCharsetThatWasSet() {
        // Given:
        Charset expected = StandardCharsets.UTF_8;
        appender.setCharset(expected);
        // When:
        Charset actual = appender.getCharset();
        // Then:
        assertEquals(expected, actual, "Getter should return the charset that was set via setCharset()");
    }

    @Test
    void getCharset_returnsCharsetThatWasSet_UTF8() {
        // After calling setCharset(StandardCharsets.UTF_8), getCharset()
        // must return the same UTF‑8 charset instance.
        Charset expected = StandardCharsets.UTF_8;
        appender.setCharset(expected);
        assertEquals(expected, appender.getCharset(), "Getter should return the charset that was set via setCharset()");
    }

    @Test
    void getCharset_returnsCharsetThatWasSet_ISO_8859_1() {
        // After calling setCharset(Charset.forName("ISO-8859-1")), getCharset()
        // must return that charset.
        Charset expected = Charset.forName("ISO-8859-1");
        appender.setCharset(expected);
        assertEquals(expected, appender.getCharset(), "Getter should return the charset that was set via setCharset()");
    }

    @Test
    void getCharset_returnsNullAfterResettingFromNonNull() {
        // Set a charset first, then reset to null; the getter should return null.
        appender.setCharset(StandardCharsets.US_ASCII);
        appender.setCharset(null);
        assertNull(appender.getCharset(), "Charset should be null after calling setCharset(null)");
    }

    @Test
    void getCharset_returnsNullWhenResettingWhileAlreadyNull() {
        // If the charset field is already null, invoking setCharset(null) must leave it null.
        appender.setCharset(null);
        assertNull(appender.getCharset(), "Charset should remain null when setCharset(null) is called on a null value");
    }

    @Test
    void getCharset_resolvesAlias_UTF8() {
        // The alias "UTF8" resolves to the standard UTF‑8 charset.
        Charset alias = Charset.forName("UTF8");
        appender.setCharset(alias);
        // StandardCharsets.UTF_8 and the alias refer to the same Charset instance.
        assertEquals(StandardCharsets.UTF_8, appender.getCharset(), "Alias \"UTF8\" should resolve to StandardCharsets.UTF_8");
    }

    @Test
    void getCharset_idempotentWhenSettingSameCharsetTwice() {
        // Calling setCharset() with the same charset instance twice must not alter the stored value.
        Charset charset = StandardCharsets.US_ASCII;
        appender.setCharset(charset);
        // second call with the same instance
        appender.setCharset(charset);
        assertEquals(charset, appender.getCharset(), "Repeated setting of the same charset should not change the stored value");
    }

    @Test
    void getCharset_returnsLastCharsetAfterMultipleChanges() {
        // Set three different charsets sequentially; the last one should be returned.
        appender.setCharset(StandardCharsets.ISO_8859_1);
        appender.setCharset(StandardCharsets.UTF_16);
        Charset last = Charset.forName("windows-1252");
        appender.setCharset(last);
        assertEquals(last, appender.getCharset(), "The last charset set should be the one returned by getCharset()");
    }

    @Test
    void getCharset_storesNonStandardCharset_UTF_16LE() {
        // UTF‑16LE is a supported charset that is not part of StandardCharsets.
        Charset expected = Charset.forName("UTF-16LE");
        appender.setCharset(expected);
        assertEquals(expected, appender.getCharset(), "Non‑standard charset UTF-16LE should be stored and returned correctly");
    }
}