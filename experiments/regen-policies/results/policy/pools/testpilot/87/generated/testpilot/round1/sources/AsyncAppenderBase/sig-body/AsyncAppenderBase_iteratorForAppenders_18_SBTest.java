package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AsyncAppenderBase#iteratorForAppenders()}.
 */
public class AsyncAppenderBase_iteratorForAppenders_18_SBTest {

    @Test
    public void testIteratorForAppenders() {
        // Create a concrete instance of the abstract AsyncAppenderBase
        AsyncAppenderBase<Object> asyncAppender = new AsyncAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op for testing
            }
        };

        // 1. When no appenders are attached, the iterator should be empty
        assertFalse("Iterator should be empty when no appenders are added",
                asyncAppender.iteratorForAppenders().hasNext());

        // 2. Attach two mock appenders
        @SuppressWarnings("unchecked")
        Appender<Object> appender1 = Mockito.mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<Object> appender2 = Mockito.mock(Appender.class);

        asyncAppender.addAppender(appender1);
        asyncAppender.addAppender(appender2);

        // 3. Verify that iterator returns the appenders in the order they were added
        java.util.Iterator<Appender<Object>> iterator = asyncAppender.iteratorForAppenders();

        assertTrue("Iterator should have first element", iterator.hasNext());
        assertSame("First element should be appender1", appender1, iterator.next());

        assertTrue("Iterator should have second element", iterator.hasNext());
        assertSame("Second element should be appender2", appender2, iterator.next());

        assertFalse("Iterator should be exhausted after two elements", iterator.hasNext());
    }
}
