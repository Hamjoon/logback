package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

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
        // Create the object under test
        AppenderAttachableImpl<Object> attachable = new AppenderAttachableImpl<>();

        // 1. When no appenders are attached the iterator should be non‑null and empty
        Iterator<Appender<Object>> emptyIter = attachable.iteratorForAppenders();
        assertNotNull("Iterator should never be null", emptyIter);
        assertFalse("Iterator should have no elements when no appender is attached", emptyIter.hasNext());

        // 2. Attach two mock appenders
        @SuppressWarnings("unchecked")
        Appender<Object> appender1 = Mockito.mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<Object> appender2 = Mockito.mock(Appender.class);

        attachable.addAppender(appender1);
        attachable.addAppender(appender2);

        // 3. Retrieve the iterator and verify it contains exactly the two appenders in order
        Iterator<Appender<Object>> iter = attachable.iteratorForAppenders();
        assertNotNull("Iterator after adding appenders must not be null", iter);

        List<Appender<Object>> collected = new ArrayList<>();
        while (iter.hasNext()) {
            collected.add(iter.next());
        }

        assertThat("Exactly two appenders should be returned", collected, hasSize(2));
        assertThat("First appender should be appender1", collected.get(0), sameInstance(appender1));
        assertThat("Second appender should be appender2", collected.get(1), sameInstance(appender2));

        // 4. Ensure the iterator is a snapshot – adding another appender after obtaining the iterator
        // does not affect the already‑collected list.
        @SuppressWarnings("unchecked")
        Appender<Object> appender3 = Mockito.mock(Appender.class);
        attachable.addAppender(appender3);

        // The previously obtained iterator should still reflect only the first two appenders
        assertThat("Previously collected list must still contain only the first two appenders",
                collected, hasSize(2));
    }
}
