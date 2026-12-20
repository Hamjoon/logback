package ch.qos.logback.core.spi;

import java.util.Iterator;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.Appender;
import ch.qos.logback.core.helpers.NOPAppender;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static org.mockito.Mockito.*;
import org.mockito.Mock;

@ExtendWith(MockitoExtension.class)
class AppenderAttachableImpl_iteratorForAppenders_Test {

    /**
     * The class under test.
     */
    private AppenderAttachableImpl<TestEvent> aai;

    /**
     * Simple event type used by the NOPAppender.
     */
    private static class TestEvent {
        // No state required for these tests.
    }

    @BeforeEach
    void setupBeforeEach() {
        aai = new AppenderAttachableImpl<>();
    }

    @AfterEach
    void teardownAfterEach() {
        aai = null;
    }

    @Test
    void testIteratorForAppenders() {
        // Arrange – create two distinct NOP appenders and add them.
        NOPAppender<TestEvent> first = new NOPAppender<>();
        // required for a valid appender
        first.start();
        aai.addAppender(first);
        NOPAppender<TestEvent> second = new NOPAppender<>();
        second.setName("second");
        second.start();
        aai.addAppender(second);
        // Act – obtain the iterator.
        Iterator<Appender<TestEvent>> iterator = aai.iteratorForAppenders();
        // Assert – the iterator should contain exactly the two appenders added.
        int count = 0;
        while (iterator.hasNext()) {
            Appender<TestEvent> app = iterator.next();
            assertTrue(app == first || app == second, "Iterator returned an unexpected appender");
            count++;
        }
        assertEquals(2, count, "Iterator did not return the expected number of appenders");
    }

    /**
     * Verify that an iterator is returned even when no appenders have been
     * attached, and that it reports no elements.
     */
    @Test
    void iteratorWhenNoAppenders() {
        Iterator<Appender<TestEvent>> iterator = aai.iteratorForAppenders();
        assertNotNull(iterator, "Iterator should never be null");
        assertFalse(iterator.hasNext(), "Iterator should have no elements when no appenders are attached");
    }

    /**
     * Basic happy‑path test: two NOP appenders are added and the iterator
     * returns exactly those two instances.
     */
    @Test
    void iteratorReturnsAllAddedAppenders() {
        // Arrange – create two distinct NOP appenders and add them.
        NOPAppender<TestEvent> first = new NOPAppender<>();
        // required for a valid appender
        first.start();
        aai.addAppender(first);
        NOPAppender<TestEvent> second = new NOPAppender<>();
        second.setName("second");
        second.start();
        aai.addAppender(second);
        // Act – obtain the iterator.
        Iterator<Appender<TestEvent>> iterator = aai.iteratorForAppenders();
        // Assert – the iterator should contain exactly the two appenders added.
        int count = 0;
        while (iterator.hasNext()) {
            Appender<TestEvent> app = iterator.next();
            assertTrue(app == first || app == second, "Iterator returned an unexpected appender");
            count++;
        }
        assertEquals(2, count, "Iterator did not return the expected number of appenders");
    }

    /**
     * The iterator returned by {@code iteratorForAppenders()} must be a snapshot
     * of the underlying {@link COWArrayList}. Adding an appender after the
     * iterator is obtained must not affect the iterator's contents.
     */
    @Test
    void iteratorIsSnapshotOfAppenderList() {
        // Arrange – add a first appender and obtain the iterator.
        NOPAppender<TestEvent> first = new NOPAppender<>();
        first.start();
        aai.addAppender(first);
        Iterator<Appender<TestEvent>> iterator = aai.iteratorForAppenders();
        // Act – add a second appender after the iterator has been created.
        NOPAppender<TestEvent> second = new NOPAppender<>();
        second.setName("second");
        second.start();
        aai.addAppender(second);
        // Assert – iterator should only contain the first appender.
        assertTrue(iterator.hasNext(), "Snapshot iterator should still have the first element");
        Appender<TestEvent> retrieved = iterator.next();
        assertSame(first, retrieved, "Iterator should contain only the appender present at creation time");
        assertFalse(iterator.hasNext(), "Iterator should not see the appender added later");
    }

    /**
     * The iterator returned must be unmodifiable; calling {@code remove()}
     * should throw {@link UnsupportedOperationException}.
     */
    @Test
    void iteratorDoesNotSupportRemove() {
        NOPAppender<TestEvent> appender = new NOPAppender<>();
        appender.start();
        aai.addAppender(appender);
        Iterator<Appender<TestEvent>> iterator = aai.iteratorForAppenders();
        assertTrue(iterator.hasNext(), "Iterator should contain the added appender");
        // move to the element
        iterator.next();
        assertThrows(UnsupportedOperationException.class, iterator::remove, "Iterator.remove() should throw UnsupportedOperationException");
    }

    /**
     * Verify that the iterator works correctly with mocked {@link Appender}
     * instances. This demonstrates that the implementation does not depend on
     * concrete appender types.
     */
    @Test
    void iteratorWorksWithMockedAppender(@Mock Appender<TestEvent> mockAppender) {
        // No stubbing is required for this test – we only need the mock instance.
        aai.addAppender(mockAppender);
        // Act – obtain iterator.
        Iterator<Appender<TestEvent>> iterator = aai.iteratorForAppenders();
        // Assert – iterator should return the same mock instance.
        assertTrue(iterator.hasNext(), "Iterator should contain the mocked appender");
        Appender<TestEvent> retrieved = iterator.next();
        assertSame(mockAppender, retrieved, "Iterator should return the exact mock instance added");
        assertFalse(iterator.hasNext(), "No further elements should be present");
    }

    /**
     * Parameterized test that adds a variable number of NOP appenders
     * (0, 1, 2) and verifies that the iterator size matches the number added.
     */
    @ParameterizedTest
    @ValueSource(ints = { 0, 1, 2 })
    void iteratorSizeMatchesNumberOfAppendersAdded(int numberOfAppenders) {
        // Arrange – add the requested number of distinct NOP appenders.
        for (int i = 0; i < numberOfAppenders; i++) {
            NOPAppender<TestEvent> app = new NOPAppender<>();
            app.setName("app-" + i);
            app.start();
            aai.addAppender(app);
        }
        // Act – obtain iterator.
        Iterator<Appender<TestEvent>> iterator = aai.iteratorForAppenders();
        // Assert – count elements via iterator.
        int count = 0;
        while (iterator.hasNext()) {
            iterator.next();
            count++;
        }
        assertEquals(numberOfAppenders, count, "Iterator should contain exactly the number of appenders added");
    }
}
