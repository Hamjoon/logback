package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.helpers.NOPAppender;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.util.COWArrayList;
import java.lang.reflect.Field;
import java.util.Iterator;
import ch.qos.logback.core.AppenderBase;

@ExtendWith(MockitoExtension.class)
class AppenderAttachableImpl_detachAppender_Test {

    private AppenderAttachableImpl<TestEvent> aai;

    /**
     * Simple event placeholder used for the generic type parameter.
     */
    private static class TestEvent {
        // No fields required for these tests.
    }

    /**
     * An Appender whose {@code equals} method is based solely on the {@code name}
     * field. This allows two distinct instances with the same name to be considered
     * equal, which is required for the “equal by name” test case.
     */
    private static class NamedAppender extends AppenderBase<TestEvent> {

        NamedAppender(String name) {
            setName(name);
        }

        @Override
        protected void append(TestEvent eventObject) {
            // No-op for tests
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj)
                return true;
            if (!(obj instanceof Appender))
                return false;
            // Compare by name – AppenderBase already stores the name.
            String otherName = ((Appender<?>) obj).getName();
            return getName() != null && getName().equals(otherName);
        }

        @Override
        public int hashCode() {
            return getName() != null ? getName().hashCode() : 0;
        }
    }

    /**
     * An Appender whose {@code equals} deliberately throws an exception.
     * Used to verify that {@code detachAppender} does not swallow such exceptions.
     */
    private static class ExceptionThrowingAppender extends AppenderBase<TestEvent> {

        @Override
        protected void append(TestEvent eventObject) {
            // No-op for tests
        }

        @Override
        public boolean equals(Object obj) {
            throw new IllegalStateException("equals exception");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        aai = new AppenderAttachableImpl<>();
    }

    @AfterEach
    void teardownAfterEach() {
        aai = null;
    }

    /**
     * Adds an appender directly to the internal {@code COWArrayList} via reflection.
     * This is required for tests that need to bypass the duplicate‑check performed
     * by {@link AppenderAttachableImpl#addAppender(Appender)}.
     */
    private void addAppenderDirectly(Appender<TestEvent> appender) throws Exception {
        Field listField = AppenderAttachableImpl.class.getDeclaredField("appenderList");
        listField.setAccessible(true);
        @SuppressWarnings("unchecked")
        COWArrayList<Appender<TestEvent>> list = (COWArrayList<Appender<TestEvent>>) listField.get(aai);
        list.add(appender);
    }

    /**
     * Returns the current number of attached appenders (used for assertions).
     */
    private int attachedCount() {
        Iterator<Appender<TestEvent>> it = aai.iteratorForAppenders();
        int cnt = 0;
        while (it.hasNext()) {
            it.next();
            cnt++;
        }
        return cnt;
    }

    /**
     * Verifies that passing {@code null} returns {@code false} and does not
     * affect the internal state.
     */
    @Test
    void detachAppender_nullAppender_returnsFalse() {
        Assertions.assertFalse(aai.detachAppender((Appender<TestEvent>) null), "detachAppender(null) should return false");
    }

    /**
     * Verifies that an attached appender can be detached successfully and that
     * it is no longer reachable via {@code getAppender}.
     */
    @Test
    void detachAppender_attachedAppender_returnsTrueAndRemoves() {
        // Arrange
        NOPAppender<TestEvent> appender = new NOPAppender<>();
        appender.setName("myAppender");
        appender.start();
        aai.addAppender(appender);
        // Act
        boolean result = aai.detachAppender(appender);
        // Assert
        Assertions.assertTrue(result, "detachAppender should return true for attached appender");
        Assertions.assertNull(aai.getAppender("myAppender"), "Appender should be removed after successful detach");
    }

    /**
     * Verifies that detaching an appender that is not attached returns {@code false}
     * and leaves the internal collection unchanged.
     */
    @Test
    void detachAppender_notAttachedAppender_returnsFalse() {
        // Arrange – create an appender but do NOT add it to the attachable.
        NOPAppender<TestEvent> unattached = new NOPAppender<>();
        unattached.setName("unattached");
        unattached.start();
        // Act
        boolean result = aai.detachAppender(unattached);
        // Assert
        Assertions.assertFalse(result, "detachAppender should return false when the appender is not attached");
    }

    /**
     * Verifies that attempting to detach the same appender twice returns {@code true}
     * the first time and {@code false} the second time.
     */
    @Test
    void detachAppender_twice_firstTrueSecondFalse() {
        // Arrange
        NOPAppender<TestEvent> appender = new NOPAppender<>();
        appender.setName("repeat");
        appender.start();
        aai.addAppender(appender);
        // First detach – should succeed.
        Assertions.assertTrue(aai.detachAppender(appender), "First detach should succeed");
        // Second detach – should fail because it is already removed.
        Assertions.assertFalse(aai.detachAppender(appender), "Second detach should return false as the appender is no longer attached");
    }

    /**
     * detachAppender - null argument
     *
     * When the supplied appender is null the method should short‑circuit and
     * return false without touching the internal list.
     */
    @Test
    void detachAppender_nullArgument_returnsFalse() {
        Assertions.assertFalse(aai.detachAppender((Appender<TestEvent>) null), "Calling detachAppender(null) must return false");
    }

    /**
     * detachAppender - appender present in list
     *
     * 1. Add a dummy appender, detach it – expect true.
     * 2. Detach the same instance again – expect false.
     */
    @Test
    void detachAppender_presentInList_firstDetachTrueSecondDetachFalse() {
        NOPAppender<TestEvent> dummy = new NOPAppender<>();
        dummy.setName("dummyAppender1");
        dummy.start();
        aai.addAppender(dummy);
        // first detach
        Assertions.assertTrue(aai.detachAppender(dummy), "First detach of an attached appender must return true");
        // second detach – already removed
        Assertions.assertFalse(aai.detachAppender(dummy), "Second detach of the same appender must return false");
    }

    /**
     * detachAppender - appender not present in list
     *
     * The appender has never been added; detach should return false.
     */
    @Test
    void detachAppender_notPresent_returnsFalse() {
        NOPAppender<TestEvent> notAdded = new NOPAppender<>();
        notAdded.setName("dummyAppender2");
        notAdded.start();
        Assertions.assertFalse(aai.detachAppender(notAdded), "Detaching an appender that was never added must return false");
    }

    /**
     * detachAppender - empty internal list
     *
     * No appender has ever been added; detach must return false.
     */
    @Test
    void detachAppender_emptyList_returnsFalse() {
        NOPAppender<TestEvent> empty = new NOPAppender<>();
        empty.setName("dummyAppenderEmpty");
        empty.start();
        Assertions.assertFalse(aai.detachAppender(empty), "Detaching from an empty list must return false");
    }

    /**
     * detachAppender - remove from list containing multiple distinct appenders
     *
     * Add two different appenders (A and B). Detach A then B, both should succeed.
     */
    @Test
    void detachAppender_multipleDistinct_successfulRemoval() {
        NOPAppender<TestEvent> appenderA = new NOPAppender<>();
        appenderA.setName("dummyAppenderA");
        appenderA.start();
        NOPAppender<TestEvent> appenderB = new NOPAppender<>();
        appenderB.setName("dummyAppenderB");
        appenderB.start();
        aai.addAppender(appenderA);
        aai.addAppender(appenderB);
        // detach A
        Assertions.assertTrue(aai.detachAppender(appenderA), "Detaching appender A should succeed");
        Assertions.assertEquals(1, attachedCount(), "Exactly one appender should remain after removing A");
        // detach B
        Assertions.assertTrue(aai.detachAppender(appenderB), "Detaching appender B should succeed");
        Assertions.assertEquals(0, attachedCount(), "All appenders should be removed after detaching B");
    }

    /**
     * detachAppender - same instance added twice (duplicate entries)
     *
     * The {@code addAppender} method prevents duplicates, therefore we add the
     * same instance twice via reflection. Each call to {@code detachAppender}
     * should remove one occurrence.
     */
    @Test
    void detachAppender_duplicateEntries() throws Exception {
        NOPAppender<TestEvent> duplicate = new NOPAppender<>();
        duplicate.setName("duplicateAppender");
        duplicate.start();
        // add the same instance twice directly to the internal list
        addAppenderDirectly(duplicate);
        addAppenderDirectly(duplicate);
        Assertions.assertEquals(2, attachedCount(), "List should contain two duplicate entries before detaching");
        // first detach – removes one occurrence
        Assertions.assertTrue(aai.detachAppender(duplicate), "First detach of duplicate should return true");
        Assertions.assertEquals(1, attachedCount(), "One duplicate should remain after first detach");
        // second detach – removes the second occurrence
        Assertions.assertTrue(aai.detachAppender(duplicate), "Second detach of duplicate should also return true");
        Assertions.assertEquals(0, attachedCount(), "No duplicates should remain after second detach");
        // third detach – nothing left
        Assertions.assertFalse(aai.detachAppender(duplicate), "Third detach should return false as list is empty");
    }

    /**
     * detachAppender - different instance but equal according to Appender.equals
     *
     * We create a custom appender that defines {@code equals} based on the name.
     * Adding the first instance and detaching with a second (equal) instance
     * must succeed.
     */
    @Test
    void detachAppender_equalByName() {
        NamedAppender first = new NamedAppender("namedAppender1");
        // same name => equals true
        NamedAppender second = new NamedAppender("namedAppender1");
        first.start();
        aai.addAppender(first);
        // detach using a different instance that is equal by name
        Assertions.assertTrue(aai.detachAppender(second), "Detach should succeed when an equal (by name) appender is supplied");
        Assertions.assertEquals(0, attachedCount(), "List should be empty after successful removal");
    }

    /**
     * detachAppender - after detachAndStopAllAppenders clears the list
     *
     * After invoking {@code detachAndStopAllAppenders}, any subsequent call to
     * {@code detachAppender} must return false because the internal list is
     * already empty.
     */
    @Test
    void detachAppender_afterDetachAndStopAllAppenders() {
        NOPAppender<TestEvent> someAppender = new NOPAppender<>();
        someAppender.setName("someAppender");
        someAppender.start();
        aai.addAppender(someAppender);
        Assertions.assertEquals(1, attachedCount(), "Appender should be attached before clearing");
        // clear the list
        aai.detachAndStopAllAppenders();
        Assertions.assertEquals(0, attachedCount(), "All appenders should be removed after detachAndStopAllAppenders");
        // attempt to detach the previously added appender
        Assertions.assertFalse(aai.detachAppender(someAppender), "Detach after detachAndStopAllAppenders must return false");
    }

    /**
     * detachAppender - appender equals throws exception
     *
     * The custom appender's {@code equals} method throws an
     * {@link IllegalStateException}. The exception should propagate out of
     * {@code detachAppender} (the method does not catch it).
     */
    @Test
    void detachAppender_equalsThrowsException_propagates() {
        ExceptionThrowingAppender badAppender = new ExceptionThrowingAppender();
        badAppender.setName("exceptionThrowingAppender");
        badAppender.start();
        // add directly – we need the appender in the list to trigger equals during removal
        Assertions.assertDoesNotThrow(() -> addAppenderDirectly(badAppender));
        IllegalStateException thrown = Assertions.assertThrows(IllegalStateException.class, () -> aai.detachAppender(badAppender), "Expected IllegalStateException to propagate from equals()");
        Assertions.assertEquals("equals exception", thrown.getMessage(), "Exception message should match the one thrown by equals()");
    }
}
