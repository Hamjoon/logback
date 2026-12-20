package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Iterator;

/**
 * Tests for {@link AsyncAppenderBase#addAppender(Appender)}.
 */
public class AsyncAppenderBase_addAppender_17_STest {

    /**
     * Verifies that {@code addAppender} correctly registers a non‑null appender
     * and that adding {@code null} results in an {@link IllegalArgumentException}.
     */
    @Test
    public void testAddAppender() {
        // --------------------------------------------------------------------
        // 1. Create a concrete AsyncAppenderBase instance (the class is abstract)
        // --------------------------------------------------------------------
        class TestAsyncAppender extends AsyncAppenderBase<Object> {
            // The abstract method buildEvent must be implemented.
            // The @Override annotation is omitted to avoid compilation issues
            // with differing method signatures across Logback versions.
            protected Object buildEvent(Object eventObject) {
                // For the purpose of this test we simply return the original event.
                return eventObject;
            }
        }

        TestAsyncAppender asyncAppender = new TestAsyncAppender();

        // --------------------------------------------------------------------
        // 2. Add a mock appender and verify it is attached
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Appender<Object> mockAppender = Mockito.mock(Appender.class);
        asyncAppender.addAppender(mockAppender);

        // The appender should now be present in the iterator returned by
        // iteratorForAppenders().
        boolean found = false;
        Iterator<Appender<Object>> it = asyncAppender.iteratorForAppenders();
        while (it.hasNext()) {
            if (it.next() == mockAppender) {
                found = true;
                break;
            }
        }
        assertTrue("The mock appender should be registered after addAppender()", found);

        // --------------------------------------------------------------------
        // 3. Adding a null appender must throw IllegalArgumentException
        // --------------------------------------------------------------------
        try {
            asyncAppender.addAppender(null);
            fail("addAppender(null) should throw IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            // expected path – nothing to do
        }
    }
}
