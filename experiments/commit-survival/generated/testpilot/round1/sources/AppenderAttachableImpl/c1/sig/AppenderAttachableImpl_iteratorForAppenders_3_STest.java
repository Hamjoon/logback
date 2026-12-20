package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import org.mockito.Mockito;
import java.util.Iterator;
import java.util.ArrayList;
import java.util.List;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;

public class AppenderAttachableImpl_iteratorForAppenders_3_STest {

    @Test
    public void testIteratorForAppenders() {
        // Create the attachable instance (type parameter can be Object)
        AppenderAttachableImpl<Object> attachable = new AppenderAttachableImpl<>();

        // 1. Verify that an empty attachable yields an empty iterator
        Iterator<Appender<Object>> emptyIt = attachable.iteratorForAppenders();
        assertFalse("Iterator should be empty when no appenders are attached", emptyIt.hasNext());

        // 2. Add two mock appenders and verify iteration order
        @SuppressWarnings("unchecked")
        Appender<Object> appender1 = Mockito.mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<Object> appender2 = Mockito.mock(Appender.class);
        attachable.addAppender(appender1);
        attachable.addAppender(appender2);

        Iterator<Appender<Object>> it = attachable.iteratorForAppenders();
        assertTrue(it.hasNext());
        assertSame("First element should be the first added appender", appender1, it.next());
        assertTrue(it.hasNext());
        assertSame("Second element should be the second added appender", appender2, it.next());
        assertFalse("Iterator should be exhausted after two elements", it.hasNext());

        // 3. Ensure the iterator is a snapshot (COWArrayList semantics):
        //    Adding a new appender after obtaining the iterator must not affect the already‑created iterator.
        @SuppressWarnings("unchecked")
        Appender<Object> appender3 = Mockito.mock(Appender.class);
        attachable.addAppender(appender3);

        // The previously obtained iterator must still be exhausted
        assertFalse("Previously obtained iterator must remain exhausted after modification", it.hasNext());

        // A new iterator should reflect all three appenders in insertion order
        Iterator<Appender<Object>> it2 = attachable.iteratorForAppenders();
        List<Appender<Object>> collected = new ArrayList<>();
        it2.forEachRemaining(collected::add);
        assertThat("New iterator should contain all three appenders in order",
                collected, contains(appender1, appender2, appender3));
    }
}
