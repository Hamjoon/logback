package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.spi.AppenderAttachable;
import ch.qos.logback.core.spi.AppenderAttachableImpl;
import ch.qos.logback.core.util.InterruptUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.Iterator;
import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;

/**
 * Tests for {@link AsyncAppenderBase#iteratorForAppenders()}.
 */
public class AsyncAppenderBase_iteratorForAppenders_17_SBTest {

    /**
     * A minimal concrete implementation of {@link AsyncAppenderBase} so that we can
     * instantiate it and exercise the {@code iteratorForAppenders()} method.
     */
    private static class TestAsyncAppender extends AsyncAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op: we are only interested in the attachable behaviour.
        }
    }

    @Test
    public void testIteratorForAppenders() {
        // Arrange: create the async appender, give it a context and start it.
        TestAsyncAppender asyncAppender = new TestAsyncAppender();
        Context ctx = new ContextBase();
        asyncAppender.setContext(ctx);
        asyncAppender.start();

        @SuppressWarnings("unchecked")
        Appender<Object> mockAppender1 = (Appender<Object>) Mockito.mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<Object> mockAppender2 = (Appender<Object>) Mockito.mock(Appender.class);

        // Act: attach the mock appenders.
        asyncAppender.addAppender(mockAppender1);
        asyncAppender.addAppender(mockAppender2);

        // Assert: iterator should return the attached appenders in insertion order.
        Iterator<Appender<Object>> iterator = asyncAppender.iteratorForAppenders();
        assertTrue("Iterator should have first element", iterator.hasNext());
        assertSame("First element should be mockAppender1", mockAppender1, iterator.next());
        assertTrue("Iterator should have second element", iterator.hasNext());
        assertSame("Second element should be mockAppender2", mockAppender2, iterator.next());
        assertFalse("Iterator should be exhausted", iterator.hasNext());

        // Act: remove the first appender and obtain a fresh iterator.
        asyncAppender.detachAppender(mockAppender1);
        Iterator<Appender<Object>> iteratorAfterRemoval = asyncAppender.iteratorForAppenders();

        // Assert: only the second appender remains.
        assertTrue("Iterator after removal should have an element", iteratorAfterRemoval.hasNext());
        assertSame("Remaining element should be mockAppender2", mockAppender2, iteratorAfterRemoval.next());
        assertFalse("Iterator after removal should be exhausted", iteratorAfterRemoval.hasNext());

        // Clean‑up
        asyncAppender.stop();
    }
}
