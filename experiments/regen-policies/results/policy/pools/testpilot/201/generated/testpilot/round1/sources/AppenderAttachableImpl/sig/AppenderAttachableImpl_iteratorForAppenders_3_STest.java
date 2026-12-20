package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Iterator;

import static org.junit.Assert.*;

public class AppenderAttachableImpl_iteratorForAppenders_3_STest {

    @Test
    public void testIteratorForAppenders() {
        // Create the attachable implementation for a concrete type (String)
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();

        // Verify that an empty attachable yields an iterator with no elements
        Iterator<Appender<String>> emptyIter = attachable.iteratorForAppenders();
        assertNotNull("Iterator should never be null", emptyIter);
        assertFalse("Empty attachable must produce an iterator with no elements", emptyIter.hasNext());

        // Create two mock appenders
        @SuppressWarnings("unchecked")
        Appender<String> appender1 = (Appender<String>) Mockito.mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<String> appender2 = (Appender<String>) Mockito.mock(Appender.class);

        // Add them to the attachable
        attachable.addAppender(appender1);
        attachable.addAppender(appender2);

        // Obtain an iterator and verify the order and presence of the appenders
        Iterator<Appender<String>> iter = attachable.iteratorForAppenders();
        assertNotNull("Iterator should not be null after adding appenders", iter);

        assertTrue("Iterator should have first element", iter.hasNext());
        assertSame("First element should be appender1", appender1, iter.next());

        assertTrue("Iterator should have second element", iter.hasNext());
        assertSame("Second element should be appender2", appender2, iter.next());

        assertFalse("Iterator should be exhausted after two elements", iter.hasNext());
    }
}
