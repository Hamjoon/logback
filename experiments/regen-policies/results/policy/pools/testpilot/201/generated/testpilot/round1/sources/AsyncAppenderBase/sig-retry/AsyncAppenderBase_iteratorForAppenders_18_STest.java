package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.spi.AppenderAttachable;
import ch.qos.logback.core.spi.AppenderAttachableImpl;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.Iterator;

import static org.junit.Assert.*;
import static org.mockito.Mockito.mock;

/**
 * Tests for {@link AsyncAppenderBase#iteratorForAppenders()}.
 */
public class AsyncAppenderBase_iteratorForAppenders_18_STest {

    private AsyncAppenderBase<Object> asyncAppender;

    @Before
    public void setUp() {
        // Create a concrete instance of the abstract AsyncAppenderBase
        asyncAppender = new AsyncAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op for the purpose of this test
            }
        };
        // The AsyncAppenderBase must be started before it can be used safely.
        asyncAppender.start();
    }

    @After
    public void tearDown() {
        // Stop the appender to shut down its worker thread (if any) and release resources.
        asyncAppender.stop();
    }

    @Test
    public void testIteratorForAppenders() {
        // Create two mock appenders
        Appender<Object> appender1 = mock(Appender.class);
        Appender<Object> appender2 = mock(Appender.class);

        // Attach the mock appenders
        asyncAppender.addAppender(appender1);
        asyncAppender.addAppender(appender2);

        // Obtain the iterator *after* both appenders have been added
        Iterator<Appender<Object>> iterator = asyncAppender.iteratorForAppenders();

        // Verify the iterator yields the appenders in the order they were added
        assertTrue("Iterator should have first element", iterator.hasNext());
        assertSame("First element should be appender1", appender1, iterator.next());

        assertTrue("Iterator should have second element", iterator.hasNext());
        assertSame("Second element should be appender2", appender2, iterator.next());

        assertFalse("Iterator should be exhausted", iterator.hasNext());
    }
}
