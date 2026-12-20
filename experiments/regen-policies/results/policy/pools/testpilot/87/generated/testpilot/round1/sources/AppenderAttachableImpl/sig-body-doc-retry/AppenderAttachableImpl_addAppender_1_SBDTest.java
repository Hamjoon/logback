package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Iterator;

import static org.junit.Assert.*;

public class AppenderAttachableImpl_addAppender_1_SBDTest {

    /** Helper to count the number of attached appenders via the public iterator. */
    private static <E> int countAppenders(AppenderAttachableImpl<E> attachable) {
        int count = 0;
        Iterator<Appender<E>> it = attachable.iteratorForAppenders();
        while (it.hasNext()) {
            it.next();
            count++;
        }
        return count;
    }

    @Test
    public void testAddAppender() {
        // create the object under test
        AppenderAttachableImpl<Object> attachable = new AppenderAttachableImpl<>();

        // initially the internal list must be empty
        assertEquals("Appender list should be empty initially", 0, countAppenders(attachable));

        // create a mock appender
        @SuppressWarnings("unchecked")
        Appender<Object> mockAppender = Mockito.mock(Appender.class);

        // add the appender – list size becomes 1
        attachable.addAppender(mockAppender);
        assertEquals("Appender list should contain one element after first add", 1, countAppenders(attachable));

        // add the same appender again – list size must stay 1 (no duplicates)
        attachable.addAppender(mockAppender);
        assertEquals("Appender list must not contain duplicates", 1, countAppenders(attachable));

        // adding a null appender must throw IllegalArgumentException
        try {
            attachable.addAppender(null);
            fail("Expected IllegalArgumentException when adding a null appender");
        } catch (IllegalArgumentException expected) {
            // expected path
        }
    }
}
