package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.helpers.NOPAppender;
import ch.qos.logback.core.read.ListAppender;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.Appender;
import ch.qos.logback.core.ContextBase;

@ExtendWith(MockitoExtension.class)
class AsyncAppenderBase_isAttached_Test {

    private AsyncAppenderBase<Integer> asyncAppender;

    private ListAppender<Integer> listAppender;

    private NOPAppender<Integer> nopAppender;

    @BeforeEach
    void setupBeforeEach() {
        asyncAppender = new AsyncAppenderBase<>();
        ContextBase context = new ContextBase();
        asyncAppender.setContext(context);
        listAppender = new ListAppender<>();
        listAppender.setContext(context);
        listAppender.setName("list");
        nopAppender = new NOPAppender<>();
        nopAppender.setContext(context);
        nopAppender.setName("nop");
    }

    @AfterEach
    void teardownAfterEach() {
        if (asyncAppender.isStarted()) {
            asyncAppender.stop();
        }
    }

    @Test
    void isAttached_returnsFalseWhenNoAppenderAdded() {
        assertFalse(asyncAppender.isAttached(listAppender), "isAttached should return false when the appender has not been added");
    }

    @Test
    void isAttached_returnsTrueAfterAppenderIsAdded() {
        asyncAppender.addAppender(listAppender);
        assertTrue(asyncAppender.isAttached(listAppender), "isAttached should return true after the appender has been added");
    }

    @Test
    void isAttached_returnsFalseAfterAppenderIsDetached() {
        asyncAppender.addAppender(listAppender);
        assertTrue(asyncAppender.isAttached(listAppender), "pre‑condition: appender must be attached");
        asyncAppender.detachAppender(listAppender);
        assertFalse(asyncAppender.isAttached(listAppender), "isAttached should return false after the appender is detached");
    }

    @Test
    void isAttached_isIndependentOfOtherAppenders() {
        asyncAppender.addAppender(listAppender);
        assertTrue(asyncAppender.isAttached(listAppender), "listAppender should be reported as attached");
        assertFalse(asyncAppender.isAttached(nopAppender), "nopAppender should not be reported as attached");
    }

    @Test
    void isAttached_handlesNullArgumentGracefully() {
        assertFalse(asyncAppender.isAttached(null), "isAttached should return false for a null argument");
    }

    @Test
    void isAttached_attachedMockAppender_returnsTrue() {
        @SuppressWarnings("unchecked")
        Appender<Integer> mockAppender = mock(Appender.class);
        when(mockAppender.getName()).thenReturn("mock");
        asyncAppender.addAppender(mockAppender);
        assertTrue(asyncAppender.isAttached(mockAppender), "The appender has been added; isAttached() must return true.");
    }

    @Test
    void isAttached_unattachedMockAppender_returnsFalse() {
        @SuppressWarnings("unchecked")
        Appender<Integer> unattachedAppender = mock(Appender.class);
        // No stubbing of getName() – it is not needed for the isAttached check.
        assertFalse(asyncAppender.isAttached(unattachedAppender), "Appender never added; isAttached() must return false.");
    }

    @Test
    void isAttached_afterDetachByInstance_returnsFalse() {
        @SuppressWarnings("unchecked")
        Appender<Integer> mockAppender = mock(Appender.class);
        when(mockAppender.getName()).thenReturn("mock");
        asyncAppender.addAppender(mockAppender);
        assertTrue(asyncAppender.isAttached(mockAppender), "pre‑condition: attached");
        asyncAppender.detachAppender(mockAppender);
        assertFalse(asyncAppender.isAttached(mockAppender), "After detachAppender(Appender) the appender must no longer be attached.");
    }

    @Test
    void isAttached_afterDetachByName_returnsFalse() {
        @SuppressWarnings("unchecked")
        Appender<Integer> mockAppender = mock(Appender.class);
        when(mockAppender.getName()).thenReturn("byName");
        asyncAppender.addAppender(mockAppender);
        assertTrue(asyncAppender.isAttached(mockAppender), "pre‑condition: attached");
        asyncAppender.detachAppender("byName");
        assertFalse(asyncAppender.isAttached(mockAppender), "After detachAppender(String) the appender must no longer be attached.");
    }

    @Test
    void isAttached_afterDetachAll_returnsFalse() {
        @SuppressWarnings("unchecked")
        Appender<Integer> firstAppender = mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<Integer> secondAppender = mock(Appender.class);
        when(firstAppender.getName()).thenReturn("first");
        when(secondAppender.getName()).thenReturn("second");
        // AsyncAppenderBase can hold only one appender; the second call replaces the first.
        asyncAppender.addAppender(firstAppender);
        asyncAppender.addAppender(secondAppender);
        // Only the second appender is actually attached.
        assertTrue(asyncAppender.isAttached(secondAppender), "Second appender must be attached before bulk detach.");
        asyncAppender.detachAndStopAllAppenders();
        assertFalse(asyncAppender.isAttached(secondAppender), "After detachAndStopAllAppenders() the appender must not be attached.");
    }

    @Test
    void isAttached_duplicateAdd_isIdempotent() {
        @SuppressWarnings("unchecked")
        Appender<Integer> mockAppender = mock(Appender.class);
        when(mockAppender.getName()).thenReturn("duplicate");
        asyncAppender.addAppender(mockAppender);
        asyncAppender.addAppender(mockAppender);
        assertTrue(asyncAppender.isAttached(mockAppender), "Adding the same appender twice should still result in a single attachment.");
    }

    @Test
    void isAttached_multipleDistinctAppenders_eachIsRecognized() {
        @SuppressWarnings("unchecked")
        Appender<Integer> firstAppender = mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<Integer> secondAppender = mock(Appender.class);
        when(firstAppender.getName()).thenReturn("first");
        when(secondAppender.getName()).thenReturn("second");
        asyncAppender.addAppender(firstAppender);
        asyncAppender.addAppender(secondAppender);
        // Because AsyncAppenderBase supports only a single appender, the second addition replaces the first.
        assertFalse(asyncAppender.isAttached(firstAppender), "First appender should no longer be attached after adding a second distinct appender.");
        assertTrue(asyncAppender.isAttached(secondAppender), "Second appender must be reported as attached.");
    }

    @Test
    void isAttached_lifecycleStartStop_doesNotChangeAttachmentState() {
        @SuppressWarnings("unchecked")
        Appender<Integer> mockAppender = mock(Appender.class);
        when(mockAppender.getName()).thenReturn("lifecycle");
        asyncAppender.addAppender(mockAppender);
        assertTrue(asyncAppender.isAttached(mockAppender), "pre‑condition: attached before start");
        asyncAppender.start();
        // The attachment survives the start call.
        assertTrue(asyncAppender.isAttached(mockAppender), "Attachment must survive start()");
        asyncAppender.stop();
        // After stop the AsyncAppenderBase clears its single attached appender.
        assertFalse(asyncAppender.isAttached(mockAppender), "After stop() the attachment should be cleared.");
    }
}
