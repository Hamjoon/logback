package ch.qos.logback.core.net;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import ch.qos.logback.core.util.OptionHelper;
import jakarta.mail.internet.InternetAddress;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.function.Function;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.helpers.CyclicBuffer;
import java.util.Map;
import java.util.HashMap;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_addTo_Test {

    // ----- Mocks ------------------------------------------------------------
    @Mock
    Context // the Logback context used by the appender
    mockContext;

    @Mock
    PatternLayoutBase<Object> // pattern layout created by makeNewToPatternLayout
    mockPatternLayout;

    // ----- Object under test ------------------------------------------------
    TestSMTPAppenderBase appender;

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} that
     * supplies no‑op implementations for the abstract methods.
     *
     * It also provides a configurable {@link Function} that creates a
     * {@link PatternLayoutBase} for a given pattern, enabling the tests to
     * inject mocks, nulls, or custom behaviours.
     *
     * The protected {@code toPatternLayoutList} is exposed through a getter
     * returning a raw list for easier assertions.
     */
    private static class TestSMTPAppenderBase extends SMTPAppenderBase<Object> {

        private Function<String, PatternLayoutBase<Object>> layoutFactory;

        private PatternLayoutBase<Object> mockLayout;

        /**
         * Allows tests to control what layout instance is produced via a factory.
         */
        void setLayoutFactory(Function<String, PatternLayoutBase<Object>> factory) {
            this.layoutFactory = factory;
        }

        /**
         * Allows tests to inject a specific mock layout (used by the original test code).
         */
        void setMockPatternLayout(PatternLayoutBase<Object> mock) {
            this.mockLayout = mock;
        }

        /**
         * Exposes the internal list for verification.
         * Returned as a raw list so that the test suite can assign it to
         * either {@code List<TestPatternLayout>} or {@code List<PatternLayoutBase<Object>>}
         * without generic type conflicts.
         */
        @SuppressWarnings({ "unchecked", "rawtypes" })
        List getToPatternLayouts() {
            // Use the protected accessor provided by the superclass.
            return (List) this.getToList();
        }

        // -------------------------------------------------------------------
        // Abstract method stubs – they are not exercised by the addTo tests.
        @Override
        protected PatternLayoutBase<Object> makeNewToPatternLayout(String toPattern) {
            if (layoutFactory != null) {
                return layoutFactory.apply(toPattern);
            }
            if (mockLayout != null) {
                return mockLayout;
            }
            return new TestPatternLayout(toPattern);
        }

        @Override
        protected Layout<Object> makeSubjectLayout(String subjectStr) {
            return null;
        }

        @Override
        protected boolean eventMarksEndOfLife(Object eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<Object> cb, StringBuffer sbuf) {
            // no‑op
        }

        @Override
        protected void subAppend(CyclicBuffer<Object> cb, Object eventObject) {
            // no‑op
        }
    }

    /**
     * Simple concrete {@link PatternLayoutBase} that records the pattern
     * string and whether {@code start()} has been called.
     */
    private static class TestPatternLayout extends PatternLayoutBase<Object> {

        private final String pattern;

        private boolean started = false;

        TestPatternLayout(String pattern) {
            this.pattern = pattern;
            setPattern(pattern);
        }

        @Override
        public void start() {
            // In real Logback this would compile the pattern; here we just mark it started.
            started = true;
        }

        @Override
        public Map<String, String> getDefaultConverterMap() {
            // For the purposes of the test an empty map is sufficient.
            return new HashMap<>();
        }

        @Override
        public boolean isStarted() {
            return started;
        }

        @Override
        public String getPattern() {
            return pattern;
        }

        // --------------------------------------------------------------------
        // PatternLayoutBase requires implementation of doLayout(Object).
        // For the unit‑tests we do not need any real formatting, so we simply
        // return an empty string.
        @Override
        public String doLayout(Object event) {
            return "";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the concrete test subclass and inject the mocked Context.
        appender = new TestSMTPAppenderBase();
        appender.setContext(mockContext);
        // The original test expected a helper method to inject the mock layout.
        appender.setMockPatternLayout(mockPatternLayout);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC and avoid cross‑test contamination.
        // ensure any internal state is cleared
        appender.stop();
        appender = null;
    }

    // ----- Tests ------------------------------------------------------------
    @Test
    void addTo_withNullArgument_throwsIllegalArgumentException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> appender.addTo(null));
        assertEquals("Null or empty <to> property", ex.getMessage());
    }

    @Test
    void addTo_withEmptyArgument_throwsIllegalArgumentException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> appender.addTo("   "));
        assertEquals("Null or empty <to> property", ex.getMessage());
    }

    @Test
    void addTo_withValidArgument_addsPatternLayoutAndInitialisesIt() {
        // Act
        appender.addTo("  test@example.com  ");
        // Verify that the returned PatternLayoutBase received the correct Context
        verify(mockPatternLayout, times(1)).setContext(mockContext);
        // Verify that the layout was started
        verify(mockPatternLayout, times(1)).start();
        // The layout should now be stored inside the appender's internal list
        List<PatternLayoutBase<Object>> stored = appender.getToPatternLayouts();
        assertEquals(1, stored.size(), "Exactly one PatternLayoutBase should have been added");
        assertSame(mockPatternLayout, stored.get(0), "The stored layout must be the mock returned by makeNewToPatternLayout");
    }

    // -----------------------------------------------------------------------
    @Test
    void addTo_trimsLeadingAndTrailingWhitespace() {
        appender.addTo("  user@example.com  ");
        assertEquals("user@example.com", ((TestPatternLayout) appender.getToPatternLayouts().get(0)).getPattern());
    }

    @Test
    void addTo_trimsVariousWhitespaceChars() {
        appender.addTo("\n\t user@example.com \t\n");
        assertEquals("user@example.com", ((TestPatternLayout) appender.getToPatternLayouts().get(0)).getPattern());
    }

    // -----------------------------------------------------------------------
    @Test
    void addTo_multipleCalls_accumulatesLayoutsInOrder() {
        appender.addTo("first@example.com");
        appender.addTo("second@example.com");
        List<TestPatternLayout> list = appender.getToPatternLayouts();
        assertEquals(2, list.size());
        assertEquals("first@example.com", list.get(0).getPattern());
        assertEquals("second@example.com", list.get(1).getPattern());
    }

    // -----------------------------------------------------------------------
    @Test
    void addTo_patternPlaceholders_areStoredUnchanged() {
        appender.addTo("%logger %msg");
        assertEquals("%logger %msg", ((TestPatternLayout) appender.getToPatternLayouts().get(0)).getPattern());
    }

    // -----------------------------------------------------------------------
    @Test
    void addTo_veryLongInput_isHandledCorrectly() {
        StringBuilder sb = new StringBuilder(10_000);
        for (int i = 0; i < 10_000; i++) {
            sb.append('a');
        }
        String longString = sb.toString();
        appender.addTo(longString);
        assertEquals(longString, ((TestPatternLayout) appender.getToPatternLayouts().get(0)).getPattern());
    }

    // -----------------------------------------------------------------------
    @Test
    void addTo_whitespaceOnlyInput_resultsInEmptyPattern() {
        appender.addTo("   \t  ");
        assertEquals("", ((TestPatternLayout) appender.getToPatternLayouts().get(0)).getPattern(), "trim() of whitespace‑only string yields empty pattern");
    }

    // -----------------------------------------------------------------------
    @Test
    void addTo_nullPatternLayoutBase_throwsNullPointerException() {
        // simulate null return
        appender.setLayoutFactory(p -> null);
        NullPointerException npe = assertThrows(NullPointerException.class, () -> appender.addTo("valid@example.com"));
        assertTrue(npe.getMessage().contains("null"), "NPE expected because layout is null");
    }

    // -----------------------------------------------------------------------
    @Test
    void addTo_invalidPattern_startThrowsException() {
        // Factory returns a layout whose start() throws IllegalStateException
        appender.setLayoutFactory(p -> new TestPatternLayout(p) {

            @Override
            public void start() {
                throw new IllegalStateException("Invalid pattern");
            }
        });
        IllegalStateException ise = assertThrows(IllegalStateException.class, () -> appender.addTo("%invalid{"));
        assertEquals("Invalid pattern", ise.getMessage());
    }

    // -----------------------------------------------------------------------
    @Test
    void addTo_nullContext_throwsNullPointerException() throws Exception {
        // Use reflection to set the protected 'context' field to null
        Field ctxField = SMTPAppenderBase.class.getDeclaredField("context");
        ctxField.setAccessible(true);
        ctxField.set(appender, null);
        NullPointerException npe = assertThrows(NullPointerException.class, () -> appender.addTo("user@example.com"));
        assertTrue(npe.getMessage().contains("null"));
    }

    // -----------------------------------------------------------------------
    @Test
    void addTo_nullInternalList_throwsNullPointerException() throws Exception {
        // Set the protected toPatternLayoutList to null via reflection
        Field listField = SMTPAppenderBase.class.getDeclaredField("toPatternLayoutList");
        listField.setAccessible(true);
        listField.set(appender, null);
        NullPointerException npe = assertThrows(NullPointerException.class, () -> appender.addTo("another@example.com"));
        assertTrue(npe.getMessage().contains("null"));
    }
}
