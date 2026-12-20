package ch.qos.logback.core.net;

import ch.qos.logback.classic.PatternLayout;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class SMTPAppenderBase_getToAsListOfString_30_SBTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and exercise {@code getToAsListOfString()}.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<ILoggingEvent> {

        @Override
        public void start() {
            // no‑op for test
        }

        @Override
        public void stop() {
            // no‑op for test
        }

        @Override
        protected void append(ILoggingEvent eventObject) {
            // no‑op for test
        }

        @Override
        protected void sendBuffer(CyclicBuffer<ILoggingEvent> cb) {
            // no‑op for test
        }

        @Override
        protected String makeSubject(CyclicBuffer<ILoggingEvent> cb) {
            return null; // not needed for this test
        }
    }

    @Test
    public void testGetToAsListOfString() throws Exception {
        // Arrange: create the appender and two pattern layouts representing e‑mail addresses
        TestSMTPAppender appender = new TestSMTPAppender();

        PatternLayout layout1 = new PatternLayout();
        layout1.setPattern("alice@example.com");
        layout1.setContext(appender.getContext());
        layout1.start();

        PatternLayout layout2 = new PatternLayout();
        layout2.setPattern("bob@example.org");
        layout2.setContext(appender.getContext());
        layout2.start();

        // Use reflection to inject the layouts into the protected toPatternLayoutList field
        Field toListField = SMTPAppenderBase.class.getDeclaredField("toPatternLayoutList");
        toListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<PatternLayoutBase<ILoggingEvent>> toPatternLayoutList =
                (List<PatternLayoutBase<ILoggingEvent>>) toListField.get(appender);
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
