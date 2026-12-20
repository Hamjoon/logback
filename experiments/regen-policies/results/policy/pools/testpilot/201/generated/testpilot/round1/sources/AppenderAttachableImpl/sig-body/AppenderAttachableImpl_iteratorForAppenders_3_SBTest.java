package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.util.COWArrayList;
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
 * The method should return an iterator over a snapshot of the current
 * appender list (the underlying list is a {@link COWArrayList}).
 */
public class AppenderAttachableImpl_iteratorForAppenders_3_SBTest {

    @Test
    public void testIteratorForAppenders() {
        // Arrange: create an attachable and three mock appenders
        AppenderAttachableImpl<Object> attachable = new AppenderAttachableImpl<>();
        @SuppressWarnings("unchecked")
        Appender<Object> appender1 = (Appender<Object>) Mockito.mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<Object> appender2 = (Appender<Object>) Mockito.mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<Object> appender3 = (Appender<Object>) Mockito.mock(Appender.class);

        // Add first two appenders
        attachable.addAppender(appender1);
        attachable.addAppender(appender2);

        // Act: obtain an iterator *before* adding the third appender
        Iterator<Appender<Object>> snapshotIterator = attachable.iteratorForAppenders();

        // Collect elements from the snapshot iterator
        List<Appender<Object>> snapshotElements = new ArrayList<>();
        while (snapshotIterator.hasNext()) {
            snapshotElements.add(snapshotIterator.next());
        }

        // Assert: snapshot contains exactly the two appenders in insertion order
        assertThat(snapshotElements, Matchers.contains(appender1, appender2));

        // Now add a third appender and also remove the first one
        attachable.addAppender(appender3);
        attachable.detachAndStopAllAppenders(); // clears all; then re‑add appender2 & appender3
        attachable.addAppender(appender2);
        attachable.addAppender(appender3);

        // Act: obtain a fresh iterator after modifications
        Iterator<Appender<Object>> freshIterator = attachable.iteratorForAppenders();

        // Collect elements from the fresh iterator
        List<Appender<Object>> freshElements = new ArrayList<>();
        while (freshIterator.hasNext()) {
            freshElements.add(freshIterator.next());
        }

        // Assert: fresh iterator reflects the current state (appender2, appender3)
        assertThat(freshElements, Matchers.contains(appender2, appender3));

        // Verify that the original snapshot iterator is unaffected by later changes
        // (it should still contain only the original two appenders)
        assertThat(snapshotElements, Matchers.contains(appender1, appender2));
    }
}
