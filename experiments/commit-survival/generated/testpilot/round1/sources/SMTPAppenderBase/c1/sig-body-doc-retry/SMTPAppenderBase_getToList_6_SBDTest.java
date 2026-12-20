package ch.qos.logback.core.net;

import ch.qos.logback.core.pattern.PatternLayout;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;
import org.mockito.Mockito;

/**
 * Tests for {@link SMTPAppenderBase#getToList()}.
 */
public class SMTPAppenderBase_getToList_6_SBDTest {

    /**
     * Minimal concrete subclass of {@link SMTPAppenderBase} that provides the
     * required abstract method implementations.  The implementations simply
     * create a new {@link PatternLayout} instance – they are not used by the
     * test but are needed for the class to be concrete.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {
        private static final long serialVersionUID = 1L;

        @Override
        protected void sendBuffer(CyclicBuffer<Object> cb) {
            // No‑op – not needed for this test
        }

        @Override
        protected PatternLayoutBase<Object> makeNewToPatternLayout(String pattern) {
            PatternLayout<Object> pl = new PatternLayout<>();
            pl.setPattern(pattern);
            return pl;
        }

        @Override
        protected PatternLayoutBase<Object> makeNewCcPatternLayout(String pattern) {
            PatternLayout<Object> pl = new PatternLayout<>();
            pl.setPattern(pattern);
            return pl;
        }

        @Override
        protected PatternLayoutBase<Object> makeNewBccPatternLayout(String pattern) {
            PatternLayout<Object> pl = new PatternLayout<>();
            pl.setPattern(pattern);
            return pl;
        }

        @Override
        protected PatternLayoutBase<Object> makeNewFromPatternLayout(String pattern) {
            PatternLayout<Object> pl = new PatternLayout<>();
            pl.setPattern(pattern);
            return pl;
        }

        @Override
        protected PatternLayoutBase<Object> makeNewReplyToPatternLayout(String pattern) {
            PatternLayout<Object> pl = new PatternLayout<>();
            pl.setPattern(pattern);
            return pl;
        }

        @Override
        protected PatternLayoutBase<Object> makeNewMessageLayout(String pattern) {
            PatternLayout<Object> pl = new PatternLayout<>();
            pl.setPattern(pattern);
            return pl;
        }

        @Override
        protected PatternLayoutBase<Object> makeSubjectLayout(String pattern) {
            PatternLayout<Object> pl = new PatternLayout<>();
            pl.setPattern(pattern);
            return pl;
        }
    }

    @Test
    public void testGetToList() {
        // Create the test appender
        TestSMTPAppender appender = new TestSMTPAppender();

        // 1. The list should be non‑null and initially empty
        List<PatternLayoutBase<Object>> initialList = appender.getToList();
        assertNotNull("Initial toList should not be null", initialList);
        assertTrue("Initial toList should be empty", initialList.isEmpty());

        // 2. Add a mock PatternLayoutBase to the list via the public getter
        @SuppressWarnings("unchecked")
        PatternLayoutBase<Object> mockLayout = Mockito.mock(PatternLayoutBase.class);
        initialList.add(mockLayout);

        // 3. Retrieve the list again and verify it contains the added layout
        List<PatternLayoutBase<Object>> afterAdd = appender.getToList();
        assertSame("Returned list instance should be the same as the internal list",
                   initialList, afterAdd);
        assertEquals("List size should be 1 after adding a layout", 1, afterAdd.size());
        assertSame("The layout in the list should be the one we added",
                   mockLayout, afterAdd.get(0));
    }
}
