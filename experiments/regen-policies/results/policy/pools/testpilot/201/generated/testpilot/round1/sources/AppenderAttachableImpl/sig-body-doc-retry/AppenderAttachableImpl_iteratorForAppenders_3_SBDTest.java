package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class AppenderAttachableImpl_iteratorForAppenders_3_SBDTest {

    @Test
    public void testIteratorForAppenders() {
        // 1. Verify behavior when no appenders are attached: iterator should be non‑null but empty
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        Iterator<Appender<String>> emptyIterator = attachable.iteratorForAppenders();
        assertNotNull("Iterator should not be null when no appenders are attached", emptyIterator);
        assertFalse("Iterator should have no elements when no appenders are attached", emptyIterator.hasNext());

        // 2. Attach two mock appenders
        @SuppressWarnings("unchecked")
        Appender<String> appender1 = (Appender<String>) Mockito.mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<String> appender2 = (Appender<String>) Mockito.mock(Appender.class);

        // Stub getName() to avoid duplicate‑name checks inside addAppender (if any)
        Mockito.when(appender1.getName()).thenReturn("appender1");
        Mockito.when(appender2.getName()).thenReturn("appender2");

        attachable.addAppender(appender1);
        attachable.addAppender(appender2);

        // 3. Retrieve the iterator and collect its elements
        Iterator<Appender<String>> iterator = attachable.iteratorForAppenders();
        assertNotNull("Iterator should not be null after appenders are added", iterator);

        List<Appender<String>> iterated = new ArrayList<>();
        while (iterator.hasNext()) {
            iterated.add(iterator.next());
        }

        // 4. Verify that the iterator returns the appenders in insertion order
        assertThat("Iterator should return exactly the attached appenders in order",
                iterated, contains(appender1, appender2));

        // 5. Ensure the iterator does not contain any extra elements
        assertThat(iterated, hasSize(2));
    }
}
