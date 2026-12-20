package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.Appender;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Tests for {@link AsyncAppenderBase#addAppender(Appender)}.
 */
public class AsyncAppenderBase_addAppender_16_STest {

    @Test
    public void testAddAppender() {
        // Create a concrete instance of AsyncAppenderBase (type parameter can be Object)
        AsyncAppenderBase<Object> asyncAppender = new AsyncAppenderBase<Object>() {};

        // Create a mock Appender and give it a name
        @SuppressWarnings("unchecked")
        Appender<Object> mockAppender = (Appender<Object>) Mockito.mock(Appender.class);
        Mockito.when(mockAppender.getName()).thenReturn("MOCK");

        // Add the mock appender
        asyncAppender.addAppender(mockAppender);

        // Verify that the appender can be retrieved by name
        assertSame("Appender should be retrievable by its name after addAppender",
                mockAppender, asyncAppender.getAppender("MOCK"));

        // Verify that the iterator contains exactly the added appender
        Iterator<Appender<Object>> it = asyncAppender.iteratorForAppenders();
        List<Appender<Object>> list = new ArrayList<>();
        it.forEachRemaining(list::add);
        assertEquals("Exactly one appender should be attached", 1, list.size());
        assertSame("The attached appender should be the mock we added", mockAppender, list.get(0));

        // Adding a null appender throws NPE in the current implementation.
        // Verify that the exception is thrown and that the existing appender remains unchanged.
        assertThrows(NullPointerException.class, () -> asyncAppender.addAppender(null));

        // The previously added appender should still be present
        assertSame("Existing appender must remain after attempting to add null",
                mockAppender, asyncAppender.getAppender("MOCK"));

        // No additional appender should have been added
        Iterator<Appender<Object>> itAfterNull = asyncAppender.iteratorForAppenders();
        List<Appender<Object>> listAfterNull = new ArrayList<>();
        itAfterNull.forEachRemaining(listAfterNull::add);
        assertEquals("Appender count must stay unchanged after adding null", 1, listAfterNull.size());
    }
}
