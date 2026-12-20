package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import java.util.Iterator;
import java.util.ArrayList;
import java.util.List;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AppenderAttachableImpl#iteratorForAppenders()}.
 */
public class AppenderAttachableImpl_iteratorForAppenders_3_SBTest {

    @Test
    public void testIteratorForAppenders() {
        // Create the attachable instance
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();

        // Create mock appenders
        @SuppressWarnings("unchecked")
        Appender<String> appender1 = (Appender<String>) Mockito.mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<String> appender2 = (Appender<String>) Mockito.mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<String> appender3 = (Appender<String>) Mockito.mock(Appender.class);

        // Add first two appenders
        attachable.addAppender(appender1);
        attachable.addAppender(appender2);

        // Obtain an iterator – this should reflect only the two appenders added so far
        Iterator<Appender<String>> iteratorSnapshot = attachable.iteratorForAppenders();

        // Verify the iterator returns the appenders in insertion order
        assertTrue("Iterator should have first element", iteratorSnapshot.hasNext());
        assertSame("First element should be appender1", appender1, iteratorSnapshot.next());

        assertTrue("Iterator should have second element", iteratorSnapshot.hasNext());
        assertSame("Second element should be appender2", appender2, iteratorSnapshot.next());

        assertFalse("Iterator should be exhausted", iteratorSnapshot.hasNext());

        // Add a third appender after the snapshot iterator was created
        attachable.addAppender(appender3);

        // The previously obtained iterator must NOT see the newly added appender (COW semantics)
        assertFalse("Snapshot iterator must not see newly added appender", iteratorSnapshot.hasNext());

        // A fresh iterator should see all three appenders
        Iterator<Appender<String>> freshIterator = attachable.iteratorForAppenders();

        // Convert the iterator to a List for easier assertion
        List<Appender<String>> freshList = new ArrayList<>();
        freshIterator.forEachRemaining(freshList::add);

        assertThat("Fresh iterator should contain three elements",
                freshList,
                contains(appender1, appender2, appender3));
    }
}
