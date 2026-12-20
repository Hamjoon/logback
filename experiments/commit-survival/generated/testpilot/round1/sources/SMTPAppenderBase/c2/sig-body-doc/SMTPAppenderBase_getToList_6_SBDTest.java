package ch.qos.logback.core.net;

import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class SMTPAppenderBase_getToList_6_SBDTest {

    /**
     * Minimal concrete subclass of {@link SMTPAppenderBase} so that we can
     * instantiate it and manipulate the protected {@code toPatternLayoutList}
     * field.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op for testing
        }

        @Override
        protected void sendBuffer(CyclicBuffer<Object> cb) {
            // No‑op for testing
        }
    }

    @Test
    public void testGetToList() {
        // Arrange: create the appender and populate its protected list
        TestSMTPAppender appender = new TestSMTPAppender();

        PatternLayoutBase<Object> pl1 = new PatternLayoutBase<>();
        pl1.setPattern("alice@example.com");
        pl1.start();

        PatternLayoutBase<Object> pl2 = new PatternLayoutBase<>();
        pl2.setPattern("bob@example.com");
        pl2.start();

        // Directly add to the protected field (accessible because we are in the same package)
        appender.toPatternLayoutList.add(pl1);
        appender.toPatternLayoutList.add(pl2);

        // Act: retrieve the list via the public getter
        List<PatternLayoutBase<Object>> toList = appender.getToList();

        // Assert: the list reflects exactly what we added
        assertNotNull("Returned list should not be null", toList);
        assertEquals("List size should match the number of added layouts", 2, toList.size());
        assertSame("First element should be the first layout added", pl1, toList.get(0));
        assertSame("Second element should be the second layout added", pl2, toList.get(1));
    }
}
