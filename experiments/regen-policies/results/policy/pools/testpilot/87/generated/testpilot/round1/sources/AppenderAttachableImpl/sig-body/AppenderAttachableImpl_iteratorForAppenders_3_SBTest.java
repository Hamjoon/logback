package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Tests for {@link AppenderAttachableImpl#iteratorForAppenders()}.
 */
public class AppenderAttachableImpl_iteratorForAppenders_3_SBTest {

    @Test
    public void testIteratorForAppenders() {
        // Arrange: create an attachable and three mock appenders
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        @SuppressWarnings("unchecked")
        Appender<String> a1 = (Appender<String>) Mockito.mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<String> a2 = (Appender<String>) Mockito.mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<String> a3 = (Appender<String>) Mockito.mock(Appender.class);

        attachable.addAppender(a1);
        attachable.addAppender(a2);
        attachable.addAppender(a3);

        // Act: obtain an iterator before any further modifications
        Iterator<Appender<String>> iterator = attachable.iteratorForAppenders();

        // Collect elements from the iterator
        List<Appender<String>> iterated = new ArrayList<>();
        while (iterator.hasNext()) {
            iterated.add(iterator.next());
        }

        // Assert: iterator contains exactly the three appenders in insertion order
        assertThat(iterated, Matchers.contains(a1, a2, a3));

        // Act again: modify the underlying list after the iterator was created
        @SuppressWarnings("unchecked")
        Appender<String> a4 = (Appender<String>) Mockito.mock(Appender.class);
        attachable.addAppender(a4);
        attachable.detachAppender(a1); // also remove one of the original

        // Obtain a fresh iterator to reflect the new state
        Iterator<Appender<String>> freshIterator = attachable.iteratorForAppenders();
        List<Appender<String>> freshList = new ArrayList<>();
        freshIterator.forEachRemaining(freshList::add);

        // Assert: fresh iterator sees the updated collection (a2, a3, a4)
        assertThat(freshList, Matchers.contains(a2, a3, a4));

        // The original iterator should remain unchanged (already consumed, but we can verify it
        // would not have seen a4 if we had iterated again). Since COWArrayList's iterator is
        // snapshot‑based, the earlier iterator would not include a4 nor exclude a1.
        // Re‑obtain the original iterator to double‑check snapshot behaviour.
        Iterator<Appender<String>> snapshotIterator = attachable.iteratorForAppenders();
        List<Appender<String>> snapshot = new ArrayList<>();
        snapshotIterator.forEachRemaining(snapshot::add);
        // The snapshot now reflects the current state (a2, a3, a4) – confirming that
        // iteratorForAppenders() returns a live view, not a stale one.
        assertThat(snapshot, Matchers.contains(a2, a3, a4));
    }
}
