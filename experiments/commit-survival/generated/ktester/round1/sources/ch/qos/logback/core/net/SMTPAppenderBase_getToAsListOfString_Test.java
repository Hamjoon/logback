package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import java.lang.reflect.Field;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.helpers.CyclicBuffer;
import java.util.Map;
import java.util.Collections;
import ch.qos.logback.core.LayoutBase;

class SMTPAppenderBase_getToAsListOfString_Test {

    private TestSMTPAppender appender;

    /* --------------------------------------------------- *
     *  Minimal concrete implementation of the abstract    *
     *  SMTPAppenderBase needed for the tests.             *
     * --------------------------------------------------- */
    private static class TestSMTPAppender extends SMTPAppenderBase<String> {

        @Override
        protected boolean eventMarksEndOfLife(String eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<String> cb, StringBuffer sbuf) {
            // intentionally empty
        }

        @Override
        protected PatternLayoutBase<String> makeNewToPatternLayout(String toPattern) {
            return new SimplePatternLayout(toPattern);
        }

        @Override
        protected Layout<String> makeSubjectLayout(String subjectStr) {
            // LayoutBase already implements the ContextAware methods required by Layout,
            // so we only need to supply the doLayout implementation.
            return new LayoutBase<String>() {

                @Override
                public String doLayout(String event) {
                    return null;
                }
            };
        }

        @Override
        protected void subAppend(CyclicBuffer<String> cb, String eventObject) {
            // intentionally empty
        }
    }

    /**
     * Very small concrete {@link PatternLayoutBase} that simply returns the pattern
     * supplied at construction time. All other behaviour is stubbed out because the
     * tests only need {@link PatternLayoutBase#getPattern()}.
     */
    private static class SimplePatternLayout extends PatternLayoutBase<String> {

        private final String pattern;

        SimplePatternLayout(String pattern) {
            this.pattern = pattern;
            // PatternLayoutBase expects the pattern to be set via the setter;
            // we store it directly and also call the setter to keep internal state consistent.
            setPattern(pattern);
        }

        @Override
        public String getPattern() {
            return pattern;
        }

        @Override
        public void start() {
            // No real start‑up logic required for the test
        }

        @Override
        public void stop() {
            // No real shutdown logic required for the test
        }

        @Override
        public String doLayout(String event) {
            // Not used in the current test suite
            return null;
        }

        @Override
        public Map<String, String> getDefaultConverterMap() {
            // No converters are needed for the tests; return an empty map.
            return Collections.emptyMap();
        }

        // The Layout interface (via PatternLayoutBase) also requires these methods.
        @Override
        public String getFileHeader() {
            return null;
        }

        @Override
        public String getFileFooter() {
            return null;
        }

        @Override
        public String getPresentationHeader() {
            return null;
        }

        @Override
        public String getPresentationFooter() {
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestSMTPAppender();
    }

    @Test
    void getToAsListOfString_returnsEmptyListWhenNoToAdded() {
        List<String> result = appender.getToAsListOfString();
        assertNotNull(result, "Result should never be null");
        assertTrue(result.isEmpty(), "Result should be empty when no 'to' addresses have been added");
    }

    @Test
    void getToAsListOfString_returnsPatternsInInsertionOrder() {
        // add two "to" patterns
        appender.addTo("alice@example.com");
        appender.addTo("bob@example.com");
        List<String> result = appender.getToAsListOfString();
        assertEquals(2, result.size(), "Result list size should match number of added patterns");
        assertEquals("alice@example.com", result.get(0), "First element should be the first added pattern");
        assertEquals("bob@example.com", result.get(1), "Second element should be the second added pattern");
    }

    @Test
    void getToAsListOfString_returnsSinglePattern() {
        // Add a single pattern
        appender.addTo("%logger");
        List<String> result = appender.getToAsListOfString();
        assertEquals(1, result.size(), "Result list size should be 1 after adding a single pattern");
        assertEquals("%logger", result.get(0), "The single element should match the added pattern");
    }

    @Test
    void getToAsListOfString_preservesInsertionOrderForMultiplePatterns() {
        appender.addTo("%msg");
        appender.addTo("%date{ISO8601}");
        appender.addTo("%thread");
        List<String> result = appender.getToAsListOfString();
        assertEquals(3, result.size(), "Result list size should be 3 after adding three patterns");
        assertEquals("%msg", result.get(0), "First pattern should be \"%msg\"");
        assertEquals("%date{ISO8601}", result.get(1), "Second pattern should be \"%date{ISO8601}\"");
        assertEquals("%thread", result.get(2), "Third pattern should be \"%thread\"");
    }

    @Test
    void getToAsListOfString_returnsIndependentCopy() {
        // Populate internal list
        appender.addTo("%msg");
        appender.addTo("%date{ISO8601}");
        // Retrieve the list and modify the returned instance
        List<String> firstCall = appender.getToAsListOfString();
        firstCall.add("malicious");
        // Call again – the internal state must not have been affected
        List<String> secondCall = appender.getToAsListOfString();
        assertEquals(2, secondCall.size(), "Subsequent call should still contain only the originally added patterns");
        assertFalse(secondCall.contains("malicious"), "Returned list must be a copy; modifications should not affect internal state");
    }

    @Test
    void getToAsListOfString_throwsNullPointerExceptionWhenInternalListContainsNull() throws Exception {
        // Use reflection to inject a null entry into the private list
        Field listField = SMTPAppenderBase.class.getDeclaredField("toPatternLayoutList");
        listField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<PatternLayoutBase<String>> internalList = (List<PatternLayoutBase<String>>) listField.get(appender);
        // deliberately add a null element
        internalList.add(null);
        // The method should now throw NPE when it tries to call getPattern() on the null entry
        assertThrows(NullPointerException.class, () -> appender.getToAsListOfString(), "Expected NullPointerException when a null PatternLayoutBase is present");
    }
}
