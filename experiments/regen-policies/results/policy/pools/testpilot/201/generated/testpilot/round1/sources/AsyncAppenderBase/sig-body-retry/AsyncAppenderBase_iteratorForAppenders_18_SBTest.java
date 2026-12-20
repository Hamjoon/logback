package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;
import java.util.ArrayList;
import java.util.List;
import org.mockito.Mockito;

/**
 * Tests for {@link AsyncAppenderBase#iteratorForAppenders()}.
 */
public class AsyncAppenderBase_iteratorForAppenders_18_SBTest {

    /**
     * Verifies that {@code iteratorForAppenders()} returns an iterator that
     * yields exactly the appenders that have been attached to the async appender,
     * in the order they were added.
     */
    @Test
    public void testIteratorForAppenders() {
        // Create a concrete instance of the abstract AsyncAppenderBase.
        AsyncAppenderBase<Object> asyncAppender = new AsyncAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op for the purpose of this test.
            }

            @Override
            public void start() {
                // No‑op.
            }

            @Override
            public void stop() {
                // No‑op.
            }
        };

        // Create two mock appenders and give them distinct names (required by Logback).
        @SuppressWarnings("unchecked")
        Appender<Object> appender1 = Mockito.mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<Object> appender2 = Mockito.mock(Appender.class);
        Mockito.when(appender1.getName()).thenReturn("appender1");
        Mockito.when(appender2.getName()).thenReturn("appender2");

        // Attach the mock appenders to the async appender.
        asyncAppender.addAppender(appender1);
        asyncAppender.addAppender(appender2);

        // Obtain the iterator from the method under test.
        Iterator<Appender<Object>> iterator = asyncAppender.iteratorForAppenders();

        // Collect the elements returned by the iterator.
        List<Appender<Object>> iteratedAppenders = new ArrayList<>();
        while (iterator.hasNext()) {
            iteratedAppenders.add(iterator.next());
        }

        // Verify that both appenders are present and in the correct order.
        assertEquals("Exactly two appenders should be iterated", 2, iteratedAppenders.size());
        assertSame("First iterated appender should be appender1", appender1, iteratedAppenders.get(0));
        assertSame("Second iterated appender should be appender2", appender2, iteratedAppenders.get(1));
    }
}
