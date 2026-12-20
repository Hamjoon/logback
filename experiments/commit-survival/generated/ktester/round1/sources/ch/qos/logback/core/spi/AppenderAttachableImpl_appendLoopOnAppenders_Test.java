package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AppenderAttachableImpl_appendLoopOnAppenders_Test {

    /**
     * Instance under test.
     */
    private AppenderAttachableImpl<TestEvent> aai;

    /**
     * Simple event class used for the generic type parameter.
     */
    private static class TestEvent {

        private final String message;

        TestEvent(String message) {
            this.message = message;
        }

        String getMessage() {
            return message;
        }
    }

    /**
     * Simple event class used for the generic type parameter when the payload is a plain {@code String}.
     */
    private static class StringEvent {

        private final String payload;

        StringEvent(String payload) {
            this.payload = payload;
        }

        @Override
        public String toString() {
            return payload;
        }
    }

    //     @BeforeEach
    void setupBeforeEach() {
        aai = new AppenderAttachableImpl<>();
    }

    //     @AfterEach
    void teardownAfterEach() {
        // Help GC and make sure each test starts with a fresh instance.
        aai = null;
    }

    @Test
    void appendLoopOnAppenders_returnsCorrectCount_andInvokesDoAppend_onEachAppender() {
        // GIVEN
        @SuppressWarnings("unchecked")
        Appender<TestEvent> appender1 = mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<TestEvent> appender2 = mock(Appender.class);
        aai.addAppender(appender1);
        aai.addAppender(appender2);
        TestEvent event = new TestEvent("e1");
        // WHEN
        int appendedCount = aai.appendLoopOnAppenders(event);
        // THEN
        assertEquals(2, appendedCount, "appendLoopOnAppenders should return the number of attached appenders");
        verify(appender1, times(1)).doAppend(event);
        verify(appender2, times(1)).doAppend(event);
        verifyNoMoreInteractions(appender1, appender2);
    }

    @Test
    void appendLoopOnAppenders_withNoAppenders_returnsZero() {
        // GIVEN
        TestEvent event = new TestEvent("e2");
        // WHEN
        int appendedCount = aai.appendLoopOnAppenders(event);
        // THEN
        assertEquals(0, appendedCount, "When no appenders are attached the count should be zero");
    }

    @Test
    void appendLoopOnAppenders_multipleCalls_accumulatesCorrectly(@Mock Appender<TestEvent> mockAppender) {
        // GIVEN
        aai.addAppender(mockAppender);
        TestEvent first = new TestEvent("first");
        TestEvent second = new TestEvent("second");
        // WHEN
        int firstCount = aai.appendLoopOnAppenders(first);
        int secondCount = aai.appendLoopOnAppenders(second);
        // THEN
        assertEquals(1, firstCount, "First call should report one appended appender");
        assertEquals(1, secondCount, "Second call should also report one appended appender");
        verify(mockAppender, times(1)).doAppend(first);
        verify(mockAppender, times(1)).doAppend(second);
    }

    @Test
    void appendLoopOnAppenders_nullEvent_noAppenders_returnsZero() {
        // GIVEN: no appenders attached, null event
        TestEvent nullEvent = null;
        // WHEN
        int count = aai.appendLoopOnAppenders(nullEvent);
        // THEN
        assertEquals(0, count, "With no appenders attached the method should return 0 even for a null event");
    }

    @Test
    void appendLoopOnAppenders_singleAppender_returnsOne_andReceivesEvent() {
        // GIVEN
        @SuppressWarnings("unchecked")
        Appender<TestEvent> mock = mock(Appender.class);
        aai.addAppender(mock);
        TestEvent ev = new TestEvent("msg1");
        // WHEN
        int count = aai.appendLoopOnAppenders(ev);
        // THEN
        assertEquals(1, count);
        verify(mock, times(1)).doAppend(ev);
    }

    @Test
    void appendLoopOnAppenders_threeAppenders_preservesOrder() {
        // GIVEN
        @SuppressWarnings("unchecked")
        Appender<TestEvent> a = mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<TestEvent> b = mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<TestEvent> c = mock(Appender.class);
        aai.addAppender(a);
        aai.addAppender(b);
        aai.addAppender(c);
        TestEvent ev = new TestEvent("msg2");
        // WHEN
        int count = aai.appendLoopOnAppenders(ev);
        // THEN
        assertEquals(3, count);
        InOrder inOrder = inOrder(a, b, c);
        inOrder.verify(a).doAppend(ev);
        inOrder.verify(b).doAppend(ev);
        inOrder.verify(c).doAppend(ev);
        verifyNoMoreInteractions(a, b, c);
    }

    @Test
    void appendLoopOnAppenders_twoAppenders_eventWithNullMessage() {
        // GIVEN
        @SuppressWarnings("unchecked")
        Appender<TestEvent> a = mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<TestEvent> b = mock(Appender.class);
        aai.addAppender(a);
        aai.addAppender(b);
        // message is null
        TestEvent ev = new TestEvent(null);
        // WHEN
        int count = aai.appendLoopOnAppenders(ev);
        // THEN
        assertEquals(2, count);
        verify(a, times(1)).doAppend(ev);
        verify(b, times(1)).doAppend(ev);
    }

    @Test
    void appendLoopOnAppenders_nullEvent_twoAppenders_returnsTwo() {
        // GIVEN
        @SuppressWarnings("unchecked")
        Appender<TestEvent> a = mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<TestEvent> b = mock(Appender.class);
        aai.addAppender(a);
        aai.addAppender(b);
        TestEvent nullEvent = null;
        // WHEN
        int count = aai.appendLoopOnAppenders(nullEvent);
        // THEN
        assertEquals(2, count);
        verify(a).doAppend(nullEvent);
        verify(b).doAppend(nullEvent);
    }

    @Test
    void appendLoopOnAppenders_stringEvent_singleStringAppender() {
        // GIVEN
        AppenderAttachableImpl<String> stringAai = new AppenderAttachableImpl<>();
        @SuppressWarnings("unchecked")
        Appender<String> stringAppender = mock(Appender.class);
        stringAai.addAppender(stringAppender);
        String payload = "sample";
        // WHEN
        int count = stringAai.appendLoopOnAppenders(payload);
        // THEN
        assertEquals(1, count);
        verify(stringAppender, times(1)).doAppend(payload);
    }

    @Test
    void appendLoopOnAppenders_firstAppenderThrowsRuntimeException_propagates() {
        // GIVEN
        @SuppressWarnings("unchecked")
        Appender<TestEvent> failing = mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<TestEvent> normal = mock(Appender.class);
        doThrow(new RuntimeException("boom")).when(failing).doAppend(any());
        aai.addAppender(failing);
        aai.addAppender(normal);
        TestEvent ev = new TestEvent("msg-exception");
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> aai.appendLoopOnAppenders(ev));
        assertEquals("boom", ex.getMessage());
        // The second appender should never be invoked because the exception aborts the loop.
        verify(normal, never()).doAppend(any());
    }

    @Test
    void appendLoopOnAppenders_selfDetachingAppender_isStillInvokedInCurrentLoop() {
        // GIVEN
        @SuppressWarnings("unchecked")
        Appender<TestEvent> selfDetaching = mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<TestEvent> second = mock(Appender.class);
        // When doAppend is called on the first appender, it removes itself from the list.
        doAnswer(invocation -> {
            aai.detachAppender(selfDetaching);
            return null;
        }).when(selfDetaching).doAppend(any());
        aai.addAppender(selfDetaching);
        aai.addAppender(second);
        TestEvent ev = new TestEvent("msg-detach");
        // WHEN
        int count = aai.appendLoopOnAppenders(ev);
        // THEN
        assertEquals(2, count, "Both appenders should be invoked because the snapshot is taken before the loop starts");
        verify(selfDetaching, times(1)).doAppend(ev);
        verify(second, times(1)).doAppend(ev);
        // After the call only the second appender should remain attached.
        assertTrue(aai.isAttached(second));
        assertFalse(aai.isAttached(selfDetaching));
    }

    @Test
    void appendLoopOnAppenders_fiveAppenders_preservesOrder() {
        // GIVEN
        List<Appender<TestEvent>> list = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            @SuppressWarnings("unchecked")
            Appender<TestEvent> mock = mock(Appender.class);
            list.add(mock);
            aai.addAppender(mock);
        }
        TestEvent ev = new TestEvent("msg-order");
        // WHEN
        int count = aai.appendLoopOnAppenders(ev);
        // THEN
        assertEquals(5, count);
        InOrder inOrder = inOrder(list.toArray());
        for (Appender<TestEvent> app : list) {
            inOrder.verify(app).doAppend(ev);
        }
        verifyNoMoreInteractions(list.toArray());
    }

    @Test
    void appendLoopOnAppenders_nullAppenderAdded_throwsNullPointerException() {
        // GIVEN
        // deliberately add a null reference
        aai.addAppender(null);
        TestEvent ev = new TestEvent("test");
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> aai.appendLoopOnAppenders(ev), "Adding a null appender should cause NPE when the loop tries to invoke doAppend");
    }

    @Test
    void appendLoopOnAppenders_appenderThrowsNullPointerException_onNullEvent() {
        // GIVEN
        @SuppressWarnings("unchecked")
        Appender<TestEvent> throwing = mock(Appender.class);
        doAnswer(invocation -> {
            TestEvent arg = invocation.getArgument(0);
            if (arg == null) {
                throw new NullPointerException("event is null");
            }
            return null;
        }).when(throwing).doAppend(any());
        aai.addAppender(throwing);
        TestEvent nullEvent = null;
        // WHEN / THEN
        NullPointerException npe = assertThrows(NullPointerException.class, () -> aai.appendLoopOnAppenders(nullEvent));
        assertEquals("event is null", npe.getMessage());
    }

    @Test
    void appendLoopOnAppenders_appenderThrowsClassCastException_dueToWrongType() {
        // GIVEN
        AppenderAttachableImpl<String> stringAai = new AppenderAttachableImpl<>();
        // A mock that casts the incoming event to String; if the event is not a String,
        // a ClassCastException will be thrown.
        @SuppressWarnings("unchecked")
        Appender<String> castingAppender = mock(Appender.class);
        doAnswer(invocation -> {
            Object obj = invocation.getArgument(0);
            // Force a cast to String – may throw ClassCastException
            @SuppressWarnings("unused")
            String s = (String) obj;
            return null;
        }).when(castingAppender).doAppend(any());
        stringAai.addAppender(castingAppender);
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> stringAai.appendLoopOnAppenders((String) (Object) Integer.valueOf(123)));
    }

    @Test
    void appendLoopOnAppenders_appenderThrowsAssertionError_propagates() {
        // GIVEN
        @SuppressWarnings("unchecked")
        Appender<TestEvent> bad = mock(Appender.class);
        doThrow(new AssertionError("serious failure")).when(bad).doAppend(any());
        aai.addAppender(bad);
        TestEvent ev = new TestEvent("sample");
        // WHEN / THEN
        AssertionError err = assertThrows(AssertionError.class, () -> aai.appendLoopOnAppenders(ev));
        assertEquals("serious failure", err.getMessage());
    }

    @Test
    void appendLoopOnAppenders_secondAppenderThrowsRuntimeException_afterFirstSucceeds() {
        // GIVEN
        @SuppressWarnings("unchecked")
        Appender<TestEvent> first = mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<TestEvent> second = mock(Appender.class);
        doThrow(new RuntimeException("second failed")).when(second).doAppend(any());
        aai.addAppender(first);
        aai.addAppender(second);
        TestEvent ev = new TestEvent("second-failure");
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> aai.appendLoopOnAppenders(ev));
        assertEquals("second failed", ex.getMessage());
        // Verify that the first appender was indeed called before the exception.
        verify(first, times(1)).doAppend(ev);
        verify(second, times(1)).doAppend(ev);
    }
}
