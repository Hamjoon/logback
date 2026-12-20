package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Iterator;

import static org.junit.Assert.*;

public class AppenderAttachableImpl_iteratorForAppenders_3_SDTest {

    @Test
    public void testIteratorForAppenders() {
        // 1. When no appenders are attached the iterator should be non‑null but empty
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        Iterator<Appender<String>> emptyIterator = attachable.iteratorForAppenders();
        assertNotNull("Expected a non‑null iterator when no appenders are attached", emptyIterator);
        assertFalse("Expected the iterator to have no elements when no appenders are attached",
                emptyIterator.hasNext());

        // 2. Attach two mock appenders
        @SuppressWarnings("unchecked")
        Appender<String> appender1 = (Appender<String>) Mockito.mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<String> appender2 = (Appender<String>) Mockito.mock(Appender.class);

        attachable.addAppender(appender1);
        attachable.addAppender(appender2);

        // 3. Retrieve the iterator and verify its contents and order
        Iterator<Appender<String>> iterator = attachable.iteratorForAppenders();
        assertNotNull("Iterator should not be null after appenders are added", iterator);

        assertTrue("Iterator should have first element", iterator.hasNext());
        assertSame("First element should be the first appender added", appender1, iterator.next());

        assertTrue("Iterator should have second element", iterator.hasNext());
        assertSame("Second element should be the second appender added", appender2, iterator.next());

        assertFalse("Iterator should be exhausted after two elements", iterator.hasNext());
    }
}
