package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Iterator;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link AppenderAttachableImpl#iteratorForAppenders()}.
 */
public class AppenderAttachableImpl_iteratorForAppenders_3_SBDTest {

    @Test
    public void testIteratorForAppenders() {
        // Create an attachable instance for a concrete event type (String)
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();

        // 1. When no appenders are attached the iterator should be non‑null and empty
        Iterator<Appender<String>> emptyIter = attachable.iteratorForAppenders();
        assertNotNull("Iterator should not be null when no appenders are attached", emptyIter);
        assertFalse("Iterator should have no elements when no appenders are attached", emptyIter.hasNext());

        // 2. Attach a first mock appender and verify the iterator returns it
        @SuppressWarnings("unchecked")
        Appender<String> appender1 = Mockito.mock(Appender.class);
        attachable.addAppender(appender1);

        Iterator<Appender<String>> iter1 = attachable.iteratorForAppenders();
        assertTrue("Iterator should have at least one element after adding an appender", iter1.hasNext());

        List<Appender<String>> collected1 = new ArrayList<>();
        iter1.forEachRemaining(collected1::add);
        assertEquals("Exactly one appender should be returned", 1, collected1.size());
        assertSame("Returned appender should be the one that was added", appender1, collected1.get(0));

        // 3. Attach a second mock appender and verify order is preserved
        @SuppressWarnings("unchecked")
        Appender<String> appender2 = Mockito.mock(Appender.class);
        attachable.addAppender(appender2);

        Iterator<Appender<String>> iter2 = attachable.iteratorForAppenders();
        List<Appender<String>> collected2 = new ArrayList<>();
        iter2.forEachRemaining(collected2::add);

        assertEquals("Two appenders should be returned after adding a second one", 2, collected2.size());
        assertSame("First appender should be the first added", appender1, collected2.get(0));
        assertSame("Second appender should be the second added", appender2, collected2.get(1));
    }
}
