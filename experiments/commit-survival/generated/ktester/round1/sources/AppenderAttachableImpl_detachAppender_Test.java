package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.helpers.NOPAppender;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.function.Executable;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import ch.qos.logback.core.AppenderBase;

@ExtendWith(MockitoExtension.class)
class AppenderAttachableImpl_detachAppender_Test {

    private AppenderAttachableImpl<TestEvent> aai;

    /* -------------------------------------------------------------
     *  Helper class used as the generic type for the AppenderAttachableImpl
     * ------------------------------------------------------------- */
    private static class TestEvent {
        // No fields required – this class merely serves as a type token.
    }

    /**
     * Helper appender whose {@code equals} method deliberately throws a
     * {@link RuntimeException}.  Used to verify that {@code detachAppender}
     * does not swallow such exceptions.
     */
    private static class RuntimeExceptionThrowingAppender extends AppenderBase<TestEvent> {

        @Override
        public void start() {
            // ensure proper start handling
            super.start();
        }

        @Override
        protected void append(TestEvent eventObject) {
            // no‑op
        }

        @Override
        public boolean equals(Object obj) {
            throw new RuntimeException("equals() failure");
        }
    }

    /**
     * Helper appender whose {@code equals} method deliberately throws an {@link Error}
     * (here an {@link AssertionError}).  Used to verify that {@code detachAppender}
     * does not catch Errors.
     */
    private static class ErrorThrowingAppender extends AppenderBase<TestEvent> {

        @Override
        public void start() {
            super.start();
        }

        @Override
        protected void append(TestEvent eventObject) {
            // no‑op
        }

        @Override
        public boolean equals(Object obj) {
            throw new AssertionError("equals() error");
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

    @Test
    void detachAppender_nullArgument_returnsFalse() {
        // GIVEN: a null appender reference
        Appender<TestEvent> nullAppender = null;
        // WHEN
        boolean result = aai.detachAppender(nullAppender);
        // THEN
        assertFalse(result, "detachAppender(null) should return false");
    }

    @Test
    void detachAppender_attachedAppender_returnsTrueAndRemovesAppender() {
        // GIVEN: two started appenders, one of them will be detached
        NOPAppender<TestEvent> first = new NOPAppender<>();
        first.setName("first");
        first.start();
        aai.addAppender(first);
        NOPAppender<TestEvent> toDetach = new NOPAppender<>();
        toDetach.setName("toDetach");
        toDetach.start();
        aai.addAppender(toDetach);
        // Pre‑condition: both appenders are present
        assertNotNull(aai.getAppender("first"));
        assertNotNull(aai.getAppender("toDetach"));
        // WHEN
        boolean result = aai.detachAppender(toDetach);
        // THEN
        assertTrue(result, "detachAppender should return true for an attached appender");
        assertNull(aai.getAppender("toDetach"), "Appender should be removed from the attachable");
        // The other appender must remain untouched
        assertNotNull(aai.getAppender("first"));
    }

    @Test
    void detachAppender_alreadyDetachedAppender_returnsFalse() {
        // GIVEN: an appender that is added and then detached
        NOPAppender<TestEvent> appender = new NOPAppender<>();
        appender.setName("solo");
        appender.start();
        aai.addAppender(appender);
        assertTrue(aai.detachAppender(appender), "Initial detach should succeed");
        // WHEN: attempt to detach the same appender again
        boolean secondDetachResult = aai.detachAppender(appender);
        // THEN
        assertFalse(secondDetachResult, "Second detach of the same appender should return false");
        assertNull(aai.getAppender("solo"), "Appender should still be absent after second detach");
    }

    @Test
    void detachAppender_multipleAppenders_detachOneLeavesOthersIntact() {
        // GIVEN: three distinct appenders
        NOPAppender<TestEvent> a1 = new NOPAppender<>();
        a1.setName("a1");
        a1.start();
        NOPAppender<TestEvent> a2 = new NOPAppender<>();
        a2.setName("a2");
        a2.start();
        NOPAppender<TestEvent> a3 = new NOPAppender<>();
        a3.setName("a3");
        a3.start();
        aai.addAppender(a1);
        aai.addAppender(a2);
        aai.addAppender(a3);
        // Pre‑condition: all three are present
        assertNotNull(aai.getAppender("a1"));
        assertNotNull(aai.getAppender("a2"));
        assertNotNull(aai.getAppender("a3"));
        // WHEN: detach the middle appender
        boolean detached = aai.detachAppender(a2);
        // THEN
        assertTrue(detached, "detachAppender should return true for a present appender");
        assertNull(aai.getAppender("a2"), "Detached appender must be removed");
        assertNotNull(aai.getAppender("a1"), "Other appenders must stay attached");
        assertNotNull(aai.getAppender("a3"), "Other appenders must stay attached");
    }

    @Test
    void detachAppender_nonAttachedAppender_returnsFalse() {
        // GIVEN: an appender that has never been added
        NOPAppender<TestEvent> neverAdded = new NOPAppender<>();
        neverAdded.setName("neverAdded");
        neverAdded.start();
        // WHEN
        boolean result = aai.detachAppender(neverAdded);
        // THEN
        assertFalse(result, "Detaching a never‑added appender must return false");
        assertNull(aai.getAppender("neverAdded"), "List must stay unchanged");
    }

    @Test
    void detachAppender_identityVsEquality_sameInstance_returnsTrue() {
        // GIVEN: an appender added to the attachable
        NOPAppender<TestEvent> appenderG1 = new NOPAppender<>();
        appenderG1.setName("G");
        appenderG1.start();
        aai.addAppender(appenderG1);
        // WHEN: detach using the exact same instance
        boolean result = aai.detachAppender(appenderG1);
        // THEN
        assertTrue(result, "Detaching the same instance should succeed");
        assertNull(aai.getAppender("G"));
    }

    @Test
    void detachAppender_identityVsEquality_differentInstanceSameName_returnsFalse() {
        // GIVEN: first instance added
        NOPAppender<TestEvent> appenderG1 = new NOPAppender<>();
        appenderG1.setName("G");
        appenderG1.start();
        aai.addAppender(appenderG1);
        // AND: a second, distinct instance with the same name
        NOPAppender<TestEvent> appenderG2 = new NOPAppender<>();
        appenderG2.setName("G");
        appenderG2.start();
        // WHEN: attempt to detach the second instance
        boolean result = aai.detachAppender(appenderG2);
        // THEN
        assertFalse(result, "Detaching a different object with the same name must fail");
        // The original appender must still be present
        assertNotNull(aai.getAppender("G"));
    }

    @Test
    void detachAppender_equalsThrowsRuntimeException_propagatesException() {
        // GIVEN: a normal appender in the list (so that remove() will iterate)
        NOPAppender<TestEvent> normal = new NOPAppender<>();
        normal.setName("normal");
        normal.start();
        aai.addAppender(normal);
        // AND: a faulty appender whose equals throws RuntimeException
        RuntimeExceptionThrowingAppender faulty = new RuntimeExceptionThrowingAppender();
        faulty.setName("faulty");
        faulty.start();
        // WHEN / THEN: the exception must propagate out of detachAppender
        Executable call = () -> aai.detachAppender(faulty);
        RuntimeException thrown = assertThrows(RuntimeException.class, call, "RuntimeException from equals() should propagate");
        assertEquals("equals() failure", thrown.getMessage());
    }

    @Test
    void detachAppender_equalsThrowsError_propagatesError() {
        // GIVEN: a normal appender in the list
        NOPAppender<TestEvent> normal = new NOPAppender<>();
        normal.setName("normal");
        normal.start();
        aai.addAppender(normal);
        // AND: a faulty appender whose equals throws an Error
        ErrorThrowingAppender errorAppender = new ErrorThrowingAppender();
        errorAppender.setName("error");
        errorAppender.start();
        // WHEN / THEN: the Error must propagate
        Executable call = () -> aai.detachAppender(errorAppender);
        AssertionError thrown = assertThrows(AssertionError.class, call, "Error from equals() should propagate");
        assertEquals("equals() error", thrown.getMessage());
    }
}
