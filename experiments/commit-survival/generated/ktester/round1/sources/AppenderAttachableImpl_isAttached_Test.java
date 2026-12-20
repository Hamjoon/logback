package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.helpers.NOPAppender;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.util.COWArrayList;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.Iterator;

@ExtendWith(MockitoExtension.class)
class AppenderAttachableImpl_isAttached_Test {

    /**
     * Instance under test
     */
    private AppenderAttachableImpl<TestEvent> aai;

    /**
     * Simple event class used by the generic type parameter
     */
    private static class TestEvent {
    }

    @BeforeEach
    void setupBeforeEach() {
        aai = new AppenderAttachableImpl<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly drop the reference – helps the GC in long test suites.
        aai = null;
    }

    @Test
    void shouldReturnFalseWhenArgumentIsNull() {
        assertFalse(aai.isAttached(null), "null argument must yield false");
    }

    @Test
    void shouldReturnFalseWhenNoAppenderHasBeenAdded() {
        Appender<TestEvent> appender = new NOPAppender<>();
        // start to mimic a real appender
        appender.start();
        assertFalse(aai.isAttached(appender), "Appender not added yet – should be false");
    }

    @Test
    void shouldReturnTrueWhenAppenderWasPreviouslyAdded() {
        // Arrange – create and add an appender
        NOPAppender<TestEvent> appender = new NOPAppender<>();
        appender.start();
        aai.addAppender(appender);
        // Act & Assert
        assertTrue(aai.isAttached(appender), "Appender was added – should be true");
    }

    @Test
    void shouldReturnFalseWhenDifferentAppenderInstanceIsChecked() {
        // Arrange – add one appender
        NOPAppender<TestEvent> added = new NOPAppender<>();
        added.setName("added");
        added.start();
        aai.addAppender(added);
        // Create another appender (different instance, same name)
        NOPAppender<TestEvent> other = new NOPAppender<>();
        // same logical name but different object
        other.setName("added");
        other.start();
        // Act & Assert
        assertFalse(aai.isAttached(other), "Different instance (even with same name) must not be considered attached");
    }

    @Test
    void shouldReturnTrueOnlyForExactlyTheSameReference() {
        // Arrange – add two distinct appenders
        NOPAppender<TestEvent> first = new NOPAppender<>();
        first.setName("first");
        first.start();
        aai.addAppender(first);
        NOPAppender<TestEvent> second = new NOPAppender<>();
        second.setName("second");
        second.start();
        aai.addAppender(second);
        // Act & Assert – each reference matches only itself
        assertTrue(aai.isAttached(first), "First appender should be attached");
        assertTrue(aai.isAttached(second), "Second appender should be attached");
        // A new appender with the same name as 'first' must not be attached
        NOPAppender<TestEvent> clone = new NOPAppender<>();
        clone.setName("first");
        clone.start();
        assertFalse(aai.isAttached(clone), "Clone (different object) must not be attached");
    }

    @Test
    void shouldReturnTrueWhenAppenderIsAmongMany() {
        // Add several appenders, the target being the last one.
        NOPAppender<TestEvent> a1 = new NOPAppender<>();
        NOPAppender<TestEvent> a2 = new NOPAppender<>();
        NOPAppender<TestEvent> target = new NOPAppender<>();
        a1.start();
        a2.start();
        target.start();
        aai.addAppender(a1);
        aai.addAppender(a2);
        aai.addAppender(target);
        assertTrue(aai.isAttached(target), "Target appender present among many should return true");
    }

    @Test
    void shouldReturnFalseWhenAppenderNotInNonEmptyList() {
        // Populate list with unrelated appenders.
        NOPAppender<TestEvent> a1 = new NOPAppender<>();
        NOPAppender<TestEvent> a2 = new NOPAppender<>();
        NOPAppender<TestEvent> notAdded = new NOPAppender<>();
        a1.start();
        a2.start();
        notAdded.start();
        aai.addAppender(a1);
        aai.addAppender(a2);
        assertFalse(aai.isAttached(notAdded), "Non‑added appender in a non‑empty list must return false");
    }

    @Test
    void shouldReturnFalseWhenAppenderEqualsButDifferentInstance() {
        // Add an appender, then create another with the same logical state.
        NOPAppender<TestEvent> original = new NOPAppender<>();
        original.setName("sameName");
        original.start();
        aai.addAppender(original);
        NOPAppender<TestEvent> duplicate = new NOPAppender<>();
        // same name, different object
        duplicate.setName("sameName");
        duplicate.start();
        assertFalse(aai.isAttached(duplicate), "Different object with identical state must not be considered attached");
    }

    @Test
    void shouldReturnTrueWhenFirstElementMatches() {
        // Add two appenders; the first one will be the query target.
        NOPAppender<TestEvent> first = new NOPAppender<>();
        NOPAppender<TestEvent> second = new NOPAppender<>();
        first.start();
        second.start();
        aai.addAppender(first);
        aai.addAppender(second);
        assertTrue(aai.isAttached(first), "First element matches – method should return true without scanning further");
    }

    @Test
    void shouldReturnTrueWhenDuplicateEntriesExist() throws Exception {
        // Bypass addAppender's duplicate‑check by inserting directly via reflection.
        NOPAppender<TestEvent> dup = new NOPAppender<>();
        dup.start();
        // Obtain the private COWArrayList field.
        Field listField = AppenderAttachableImpl.class.getDeclaredField("appenderList");
        listField.setAccessible(true);
        @SuppressWarnings("unchecked")
        COWArrayList<Appender<TestEvent>> list = (COWArrayList<Appender<TestEvent>>) listField.get(aai);
        // Insert the same instance twice.
        list.add(dup);
        list.add(dup);
        assertTrue(aai.isAttached(dup), "Even with duplicate references, isAttached must return true");
    }

    @Test
    void shouldReturnFalseAfterDetachAppender() {
        NOPAppender<TestEvent> appender = new NOPAppender<>();
        appender.start();
        aai.addAppender(appender);
        // Detach the appender.
        boolean detached = aai.detachAppender(appender);
        assertTrue(detached, "detachAppender should report successful removal");
        // Now isAttached must be false.
        assertFalse(aai.isAttached(appender), "After detachment the appender should no longer be reported as attached");
    }

    @Test
    void shouldReturnFalseAfterDetachAllAppenders() {
        // Add several appenders.
        NOPAppender<TestEvent> a1 = new NOPAppender<>();
        NOPAppender<TestEvent> a2 = new NOPAppender<>();
        a1.start();
        a2.start();
        aai.addAppender(a1);
        aai.addAppender(a2);
        // Remove all.
        aai.detachAndStopAllAppenders();
        // Both should be reported as not attached.
        assertFalse(aai.isAttached(a1), "After detachAll, first appender must be false");
        assertFalse(aai.isAttached(a2), "After detachAll, second appender must be false");
    }

    @Test
    void shouldReturnFalseWhenListContainsNullEntry() throws Exception {
        // Create a valid appender that will NOT be added.
        NOPAppender<TestEvent> someAppender = new NOPAppender<>();
        someAppender.start();
        // Insert a null entry directly into the internal list.
        Field listField = AppenderAttachableImpl.class.getDeclaredField("appenderList");
        listField.setAccessible(true);
        @SuppressWarnings("unchecked")
        COWArrayList<Appender<TestEvent>> list = (COWArrayList<Appender<TestEvent>>) listField.get(aai);
        // manually add a null reference
        list.add(null);
        // The method must safely skip the null and return false for a non‑present appender.
        assertFalse(aai.isAttached(someAppender), "Presence of a null entry must not cause NPE and must return false for absent appender");
    }
}
