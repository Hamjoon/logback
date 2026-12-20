package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import java.util.Iterator;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AppenderAttachableImpl#iteratorForAppenders()}.
 */
public class AppenderAttachableImpl_iteratorForAppenders_3_SBDTest {

    @Test
    public void testIteratorForAppenders() {
        // ---------- non‑empty attachable ----------
        AppenderAttachableImpl<Object> attachable = new AppenderAttachableImpl<>();

        @SuppressWarnings("unchecked")
        Appender<Object> appender1 = (Appender<Object>) Mockito.mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<Object> appender2 = (Appender<Object>) Mockito.mock(Appender.class);

        // attach two appenders
        attachable.addAppender(appender1);
        attachable.addAppender(appender2);

        // obtain iterator and verify its contents and order
        Iterator<Appender<Object>> it = attachable.iteratorForAppenders();
        assertNotNull("Iterator should never be null", it);
        assertTrue("Iterator should have first element", it.hasNext());
        assertSame("First element should be appender1", appender1, it.next());
        assertTrue("Iterator should have second element", it.hasNext());
        assertSame("Second element should be appender2", appender2, it.next());
        assertFalse("Iterator should be exhausted", it.hasNext());

        // verify that the iterator is a snapshot (COWArrayList semantics)
        // adding another appender after iterator creation must not affect the iterator
        @SuppressWarnings("unchecked")
        Appender<Object> appender3 = (Appender<Object>) Mockito.mock(Appender.class);
        attachable.addAppender(appender3);
        assertFalse("Previously obtained iterator must not see newly added appender",
                it.hasNext());

        // ---------- empty attachable ----------
        AppenderAttachableImpl<Object> emptyAttachable = new AppenderAttachableImpl<>();
        Iterator<Appender<Object>> emptyIt = emptyAttachable.iteratorForAppenders();
        assertNotNull("Iterator for empty attachable should not be null", emptyIt);
        assertFalse("Iterator for empty attachable should have no elements", emptyIt.hasNext());
    }
}
