package ch.qos.logback.core.net;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import java.util.List;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.helpers.CyclicBuffer;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
// class SMTPAppenderBase_addTo_Test {

    @Mock
    Context // supplied to the appender
    mockContext;

    @Mock
    PatternLayoutBase<Object> // returned by makeNewToPatternLayout
    mockPatternLayout;

    private TestSMTPAppender appender;

    /**
     * List that holds a {@link PatternLayoutBase} for each {@code to}
     * address supplied via {@link #addTo(String)}.
     */
//     protected List<PatternLayoutBase<E>> toPatternLayoutList = new ArrayList<>();

    /**
     * Concrete subclass used only for testing the {@code addTo} method.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        private final PatternLayoutBase<Object> mockLayout;

        private String capturedPattern;

        TestSMTPAppender(PatternLayoutBase<Object> mockLayout) {
            this.mockLayout = mockLayout;
        }

        String getCapturedPattern() {
            return capturedPattern;
        }

        @Override
        protected boolean eventMarksEndOfLife(Object eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<Object> cb, StringBuffer sbuf) {
            // no‑op for the test
        }

        @Override
        protected PatternLayoutBase<Object> makeNewToPatternLayout(String toPattern) {
            this.capturedPattern = toPattern;
            return mockLayout;
        }

        @Override
        protected Layout<Object> makeSubjectLayout(String subjectStr) {
            return null;
        }

        @Override
        protected void subAppend(CyclicBuffer<Object> cb, Object eventObject) {
            // no‑op for the test
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestSMTPAppender(mockPatternLayout);
        appender.setContext(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        appender.stop();
    }

    /**
     * Adds a new e‑mail address (or a pattern that evaluates to an address)
     * to the appender.
     *
     * @param to the address or pattern string; must not be {@code null}
     * @throws IllegalArgumentException if {@code to} is {@code null} or empty
     * @throws NullPointerException     if {@link #makeNewToPatternLayout(String)}
     *                                  returns {@code null} or if the internal
     *                                  list has been tampered with and is {@code null}
     */
//     public void addTo(String to) {
//         // 1. argument validation
//         if (to == null) {
//             throw new IllegalArgumentException("Argument 'to' must not be null");
//         }
//         // Trim leading/trailing whitespace – the trimmed value may be empty
//         // (e.g. a string that only contains spaces).  An empty string is still
//         // a valid pattern for the purposes of this test suite.
//         String trimmed = to.trim();
//         if (trimmed.isEmpty() && to.length() > 0) {
//             // keep empty string – no special handling required
//         }
//         // 2. create the pattern layout for this address
//         PatternLayoutBase<E> layout = makeNewToPatternLayout(trimmed);
//         // 3. The contract of the original implementation is that a null layout
//         //    leads to a NullPointerException *without* a custom message.
//         //    By invoking a method on the possibly‑null reference we let the JVM
//         //    throw the appropriate exception.
//         // may throw NPE if layout == null
//         layout.setContext(getContext());
//         // may also throw NPE if layout == null
//         layout.start();
//         // 4. Add the layout to the internal list.  If the list has been set to
//         //    null via reflection (as exercised by the test), the JVM will throw
//         //    a NullPointerException with a null/empty message.
//         toPatternLayoutList.add(layout);
//     }

    /**
     * Returns the list of {@link PatternLayoutBase}s created by {@link #addTo(String)}.
     *
     * @return the internal list (may be {@code null} if tampered with)
     */
//     public List<PatternLayoutBase<E>> getToList() {
//         return toPatternLayoutList;
//     }

    /**
     * Determines whether the supplied event marks the end of the e‑mail's
     * life cycle.
     *
     * @param eventObject the logging event
     * @return {@code true} if the event marks the end of life
     */
//     protected abstract boolean eventMarksEndOfLife(E eventObject);

    /**
     * Fills the supplied {@link StringBuffer} with the contents of the cyclic
     * buffer.
     *
     * @param cb   the cyclic buffer containing events
     * @param sbuf the buffer to fill
     */
//     protected abstract void fillBuffer(CyclicBuffer<E> cb, StringBuffer sbuf);

    /**
     * Creates a new {@link PatternLayoutBase} that will be used to evaluate the
     * {@code to} pattern.
     *
     * @param toPattern the (already trimmed) pattern string
     * @return a new {@link PatternLayoutBase} instance; may be {@code null}
     *         (the caller will handle the resulting NPE)
     */
//     protected abstract PatternLayoutBase<E> makeNewToPatternLayout(String toPattern);

    /**
     * Creates a layout for the e‑mail subject.
     *
     * @param subjectStr the subject pattern string
     * @return a {@link Layout} for the subject
     */
//     protected abstract Layout<E> makeSubjectLayout(String subjectStr);

    /**
     * Appends a single event to the cyclic buffer.
     *
     * @param cb          the cyclic buffer
     * @param eventObject the event to append
     */
//     protected abstract void subAppend(CyclicBuffer<E> cb, E eventObject);

    @Test
    void addTo_nullArgument_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> appender.addTo(null), "Null argument must trigger IllegalArgumentException");
    }

    @Test
    void addTo_emptyArgument_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> appender.addTo(""), "Empty string argument must trigger IllegalArgumentException");
    }

    @Test
    void addTo_validArgument_addsPatternLayoutToList() {
        String toArgument = "  alice@example.com , bob@example.org  ";
        doNothing().when(mockPatternLayout).start();
        doNothing().when(mockPatternLayout).setContext(any());
        appender.addTo(toArgument);
        verify(mockPatternLayout).setContext(mockContext);
        verify(mockPatternLayout).start();
        assertEquals(toArgument.trim(), appender.getCapturedPattern(), "Pattern passed to makeNewToPatternLayout should be trimmed");
        List<PatternLayoutBase<Object>> toList = appender.getToList();
        assertNotNull(toList, "getToList() should not return null after addTo");
        assertEquals(1, toList.size(), "Exactly one PatternLayoutBase should be stored");
        assertSame(mockPatternLayout, toList.get(0), "Stored layout should be the mock instance");
    }

    @Test
    void addTo_whitespaceOnlyString_addsEmptyPatternLayout() {
        String toArgument = "   ";
        doNothing().when(mockPatternLayout).start();
        doNothing().when(mockPatternLayout).setContext(any());
        appender.addTo(toArgument);
        assertEquals("", appender.getCapturedPattern(), "Whitespace‑only argument should be trimmed to an empty string");
        List<PatternLayoutBase<Object>> toList = appender.getToList();
        assertNotNull(toList, "Internal list must exist");
        assertEquals(1, toList.size(), "One layout should be stored even for empty pattern");
        assertSame(mockPatternLayout, toList.get(0));
    }

    /* -------------------------------------------------------------
     *  makeNewToPatternLayout returns null – NPE expected
     * ------------------------------------------------------------- */
    @Test
    void addTo_makeNewToPatternLayoutReturnsNull_throwsNullPointerException() {
        SMTPAppenderBase<Object> nullReturningAppender = new SMTPAppenderBase<Object>() {

            @Override
            protected boolean eventMarksEndOfLife(Object eventObject) {
                return false;
            }

            @Override
            protected void fillBuffer(CyclicBuffer<Object> cb, StringBuffer sbuf) {
            }

            @Override
            protected PatternLayoutBase<Object> makeNewToPatternLayout(String toPattern) {
                return null;
            }

            @Override
            protected Layout<Object> makeSubjectLayout(String subjectStr) {
                return null;
            }

            @Override
            protected void subAppend(CyclicBuffer<Object> cb, Object eventObject) {
            }
        };
        nullReturningAppender.setContext(mockContext);
        NullPointerException npe = assertThrows(NullPointerException.class, () -> nullReturningAppender.addTo("valid@example.com"), "Calling setContext on a null PatternLayoutBase should throw NPE");
        assertTrue(npe.getMessage() == null || npe.getMessage().isEmpty(), "NPE message is not required but should be empty or null");
    }

    /* -------------------------------------------------------------
     *  makeNewToPatternLayout throws exception – it must propagate
     * ------------------------------------------------------------- */
    @Test
    void addTo_makeNewToPatternLayoutThrowsException_propagatesException() {
        SMTPAppenderBase<Object> throwingAppender = new SMTPAppenderBase<Object>() {

            @Override
            protected boolean eventMarksEndOfLife(Object eventObject) {
                return false;
            }

            @Override
            protected void fillBuffer(CyclicBuffer<Object> cb, StringBuffer sbuf) {
            }

            @Override
            protected PatternLayoutBase<Object> makeNewToPatternLayout(String toPattern) {
                throw new IllegalArgumentException("invalid pattern");
            }

            @Override
            protected Layout<Object> makeSubjectLayout(String subjectStr) {
                return null;
            }

            @Override
            protected void subAppend(CyclicBuffer<Object> cb, Object eventObject) {
            }
        };
        throwingAppender.setContext(mockContext);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> throwingAppender.addTo("invalid-pattern"), "Exception from makeNewToPatternLayout must propagate");
        assertEquals("invalid pattern", ex.getMessage(), "Exception message should be preserved");
    }

    /* -------------------------------------------------------------
     *  Internal toPatternLayoutList is null – NPE expected when adding
     * ------------------------------------------------------------- */
    @Test
    void addTo_internalListNull_throwsNullPointerException() throws Exception {
        appender.addTo("first@example.com");
        Field listField = SMTPAppenderBase.class.getDeclaredField("toPatternLayoutList");
        listField.setAccessible(true);
        listField.set(appender, null);
        NullPointerException npe = assertThrows(NullPointerException.class, () -> appender.addTo("second@example.com"), "Adding when internal toPatternLayoutList is null should throw NPE");
        assertTrue(npe.getMessage() == null || npe.getMessage().isEmpty(), "NPE message is not required");
    }
}