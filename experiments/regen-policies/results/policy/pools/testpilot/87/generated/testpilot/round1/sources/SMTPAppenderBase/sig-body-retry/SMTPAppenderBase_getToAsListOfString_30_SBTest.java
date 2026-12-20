package ch.qos.logback.core.net;

import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;

/**
 * Fixed test for {@link SMTPAppenderBase#getToAsListOfString()}.
 *
 * <p>This version removes the dependency on the {@code logback‑classic} module
 * (which provides {@code PatternLayout} and {@code ILoggingEvent}) and instead
 * uses a tiny stub implementation of {@link PatternLayoutBase}.  The generic
 * type parameters are erased (raw types) so that the test can compile against
 * the core Logback API only.</p>
 */
public class SMTPAppenderBase_getToAsListOfString_30_SBTest {

    /**
     * Very small {@link PatternLayoutBase} implementation that does not perform
     * any real formatting – it only stores the pattern string.
     */
    private static class SimplePatternLayout extends PatternLayoutBase<Object> {
        @Override
        public String doLayout(Object event) {
            // No actual layout needed for the test.
            return "";
        }
    }

    /**
     * Minimal concrete {@link SMTPAppenderBase} implementation required for the
     * test.  All abstract methods are overridden with no‑op bodies; the only
     * method that matters for the test is {@link #makeNewToPatternLayout(String)}.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase {

        @Override
        public void start() {
            // no‑op for test
        }

        @Override
        public void stop() {
            // no‑op for test
        }

        @Override
        protected void append(Object eventObject) {
            // no‑op for test
        }

        @Override
        protected void sendBuffer(CyclicBuffer cb) {
            // no‑op for test
        }

        @Override
        protected String makeSubject(CyclicBuffer cb) {
            return null; // not needed for this test
        }

        @Override
        protected PatternLayoutBase makeNewToPatternLayout(String pattern) {
            SimplePatternLayout pl = new SimplePatternLayout();
            pl.setPattern(pattern);
            pl.setContext(getContext());
            pl.start();
            return pl;
        }
    }

    @Test
    public void testGetToAsListOfString() throws Exception {
        // Arrange: create the appender and two pattern layouts representing e‑mail addresses
        TestSMTPAppender appender = new TestSMTPAppender();

        SimplePatternLayout layout1 = new SimplePatternLayout();
        layout1.setPattern("alice@example.com");
        layout1.setContext(appender.getContext());
        layout1.start();

        SimplePatternLayout layout2 = new SimplePatternLayout();
        layout2.setPattern("bob@example.org");
        layout2.setContext(appender.getContext());
        layout2.start();

        // Use reflection to inject the layouts into the protected toPatternLayoutList field
        Field toListField = SMTPAppenderBase.class.getDeclaredField("toPatternLayoutList");
        toListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<PatternLayoutBase> toPatternLayoutList =
                (List<PatternLayoutBase>) toListField.get(appender);
        if (toPatternLayoutList == null) {
            toPatternLayoutList = new ArrayList<>();
            toListField.set(appender, toPatternLayoutList);
        }
        toPatternLayoutList.add(layout1);
        toPatternLayoutList.add(layout2);

        // Act: retrieve the list of strings
        List<String> result = appender.getToAsListOfString();

        // Assert: the result must contain the patterns in the same order
        List<String> expected = new ArrayList<>();
        expected.add("alice@example.com");
        expected.add("bob@example.org");

        assertEquals("The list returned by getToAsListOfString() does not match the expected patterns",
                expected, result);
    }
}
