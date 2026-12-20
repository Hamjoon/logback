package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.util.AbstractList;
import java.util.ArrayList;

@ExtendWith(MockitoExtension.class)
class StaxEventRecorder_getLastEvent_Test {

    private static Context context;

    @BeforeAll
    static void setupBeforeAll() {
        // a shared Context for all tests
        context = new ContextBase();
    }

    @AfterAll
    static void teardownAfterAll() {
        // clean up the shared Context
        context = null;
    }

    /**
     * Verify that {@code getLastEvent()} returns {@code null} when the recorder
     * has not recorded any events.
     */
    @Test
    void getLastEventReturnsNullWhenEmpty() {
        StaxEventRecorder recorder = new StaxEventRecorder(context);
        assertNull(recorder.getLastEvent(), "Expected null when no events have been recorded");
    }

    /**
     * Verify that the single event added to the recorder is returned.
     */
    @Test
    void getLastEventReturnsOnlyEventWhenOneElement() {
        StaxEventRecorder recorder = new StaxEventRecorder(context);
        StaxEvent mockEvent = mock(StaxEvent.class);
        // getEventList() returns the internal list – we can safely add to it
        List<StaxEvent> list = recorder.getEventList();
        list.add(mockEvent);
        assertSame(mockEvent, recorder.getLastEvent(), "The only event added should be returned as the last event");
    }

    /**
     * Verify that the most recently added event is returned when several events
     * are present.
     */
    @Test
    void getLastEventReturnsMostRecentWhenMultipleElements() {
        StaxEventRecorder recorder = new StaxEventRecorder(context);
        StaxEvent first = mock(StaxEvent.class);
        StaxEvent second = mock(StaxEvent.class);
        StaxEvent third = mock(StaxEvent.class);
        List<StaxEvent> list = recorder.getEventList();
        list.add(first);
        list.add(second);
        list.add(third);
        assertSame(third, recorder.getLastEvent(), "The last event added should be returned");
    }

    /**
     * Dead‑branch test: force {@code size == 0} while {@code isEmpty()} returns
     * {@code false}. The method should still return {@code null}.
     */
    @Test
    void getLastEventDeadBranchWhenSizeZeroButNotEmpty() throws Exception {
        StaxEventRecorder recorder = new StaxEventRecorder(context);
        // custom list that lies about emptiness
        List<StaxEvent> lyingList = new AbstractList<StaxEvent>() {

            @Override
            public StaxEvent get(int index) {
                // never called
                throw new IndexOutOfBoundsException();
            }

            @Override
            public int size() {
                // size == 0
                return 0;
            }

            @Override
            public boolean isEmpty() {
                // lies: reports not empty
                return false;
            }
        };
        // inject the custom list via reflection
        Field field = StaxEventRecorder.class.getDeclaredField("eventList");
        field.setAccessible(true);
        field.set(recorder, lyingList);
        assertNull(recorder.getLastEvent(), "When size == 0 but isEmpty() == false, getLastEvent() must return null");
    }

    /**
     * Verify that a {@code null} element stored as the last entry is returned
     * unchanged.
     */
    @Test
    void getLastEventReturnsNullWhenLastElementIsNull() {
        StaxEventRecorder recorder = new StaxEventRecorder(context);
        StaxEvent first = mock(StaxEvent.class);
        // second element is explicitly null
        List<StaxEvent> list = recorder.getEventList();
        list.add(first);
        list.add(null);
        assertNull(recorder.getLastEvent(), "If the last element in the list is null, getLastEvent() should return null");
    }

    /**
     * Force the private {@code eventList} field to {@code null}. The call to
     * {@code eventList.isEmpty()} should throw a {@link NullPointerException}.
     */
    @Test
    void getLastEventThrowsNPEWhenInternalListIsNull() throws Exception {
        StaxEventRecorder recorder = new StaxEventRecorder(context);
        // set the private field to null via reflection
        Field field = StaxEventRecorder.class.getDeclaredField("eventList");
        field.setAccessible(true);
        field.set(recorder, null);
        assertThrows(NullPointerException.class, recorder::getLastEvent, "Calling getLastEvent() with a null internal list must throw NPE");
    }
}
