package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Iterator;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class AppenderAttachableImpl_iteratorForAppenders_3_STest {

    @Test
    public void testIteratorForAppenders() {
        // Create the attachable instance for a concrete type (String)
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();

        // Create mock appenders
        @SuppressWarnings("unchecked")
        Appender<String> appender1 = (Appender<String>) Mockito.mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<String> appender2 = (Appender<String>) Mockito.mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<String> appender3 = (Appender<String>) Mockito.mock(Appender.class);

        // Add two appenders
        attachable.addAppender(appender1);
        attachable.addAppender(appender2);

        // Obtain an iterator – it should reflect the state at this moment
        Iterator<Appender<String>> iterator = attachable.iteratorForAppenders();

        // Verify iterator contents (order must be insertion order)
        assertTrue("Iterator should have first element", iterator.hasNext());
        assertSame("First element should be appender1", appender1, iterator.next());

        assertTrue("Iterator should have second element", iterator.hasNext());
        assertSame("Second element should be appender2", appender2, iterator.next());

        assertFalse("Iterator should be exhausted", iterator.hasNext());

        // The iterator returned by a COWArrayList is unmodifiable – remove() must throw
        iterator = attachable.iteratorForAppenders(); // get a fresh iterator
        assertTrue(iterator.hasNext());
        try {
            iterator.remove();
            fail("Expected UnsupportedOperationException from iterator.remove()");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }

        // Add a third appender *after* the iterator was created
        Iterator<Appender<String>> staleIterator = attachable.iteratorForAppenders();
        attachable.addAppender(appender3);

        // The stale iterator must not see the newly added appender
        assertTrue(staleIterator.hasNext());
        assertSame(appender1, staleIterator.next());
        assertTrue(staleIterator.hasNext());
        assertSame(appender2, staleIterator.next());
        assertFalse("Stale iterator should not see the third appender", staleIterator.hasNext());

        // A fresh iterator must see all three appenders
        Iterator<Appender<String>> freshIterator = attachable.iteratorForAppenders();
        assertThat(freshIterator, notNullValue());
        assertThat(freshIterator, instanceOf(Iterator.class));

        // Collect elements from the fresh iterator
        assertTrue(freshIterator.hasNext());
        assertSame(appender1, freshIterator.next());
        assertTrue(freshIterator.hasNext());
        assertSame(appender2, freshIterator.next());
        assertTrue(freshIterator.hasNext());
        assertSame(appender3, freshIterator.next());
        assertFalse(freshIterator.hasNext());
    }
}
