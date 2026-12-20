package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mockito;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.AbstractList;
import java.util.ArrayList;
import java.util.List;

@ExtendWith(MockitoExtension.class)
class StaxEventRecorder_getLastEvent_Test {

    private static Context context;

    private StaxEventRecorder recorder;

    @BeforeAll
    static void setupBeforeAll() {
        // a simple Context implementation provided by Logback
        context = new ContextBase();
    }

    @BeforeEach
    void setupBeforeEach() {
        // create a fresh recorder for each test
        recorder = new StaxEventRecorder(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // no resources to clean up for this recorder
        recorder = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        context = null;
    }

    @Test
    void getLastEvent_returnsNullWhenEventListIsEmpty() {
        // Given: a newly created recorder (its eventList is empty)
        // When: we ask for the last event
        StaxEvent last = recorder.getLastEvent();
        // Then: the result must be null
        assertNull(last, "Expected null when no events have been recorded");
    }

    @Test
    void getLastEvent_returnsMostRecentEvent() {
        // Given: a recorder with two mocked StaxEvent instances
        StaxEvent first = Mockito.mock(StaxEvent.class);
        StaxEvent second = Mockito.mock(StaxEvent.class);
        // Directly manipulate the package‑private list (allowed because we are in the same package)
        recorder.eventList.add(first);
        recorder.eventList.add(second);
        // When: we retrieve the last event
        StaxEvent last = recorder.getLastEvent();
        // Then: it should be the second (most recently added) event
        assertNotNull(last, "Last event should not be null when list contains elements");
        assertSame(second, last, "The returned event must be the most recent one added");
    }

    @Test
    void getLastEvent_returnsSameInstanceWhenOnlyOneEvent() {
        // Given: a recorder with a single mocked event
        StaxEvent only = Mockito.mock(StaxEvent.class);
        recorder.eventList.add(only);
        // When: we retrieve the last event
        StaxEvent last = recorder.getLastEvent();
        // Then: it must be the same instance we added
        assertSame(only, last, "When only one event exists, getLastEvent should return that event");
    }

    @Test
    void getLastEvent_returnsNullAfterClearingList() {
        // Given: a recorder with several events
        recorder.eventList.add(Mockito.mock(StaxEvent.class));
        recorder.eventList.add(Mockito.mock(StaxEvent.class));
        // When: we clear the internal list
        recorder.eventList.clear();
        // Then: getLastEvent should return null
        assertTrue(recorder.eventList.isEmpty(), "eventList should be empty after clear()");
        assertNull(recorder.getLastEvent(), "Expected null after clearing the event list");
    }

    @Test
    void getLastEvent_throwsNullPointerExceptionWhenInternalListIsNull() throws Exception {
        // Given: force the internal eventList field to null via reflection
        Field listField = StaxEventRecorder.class.getDeclaredField("eventList");
        listField.setAccessible(true);
        listField.set(recorder, null);
        // When / Then: invoking getLastEvent should throw NPE because it tries to call isEmpty()
        Executable call = recorder::getLastEvent;
        assertThrows(NullPointerException.class, call, "Calling getLastEvent with a null internal list should throw NullPointerException");
    }

    @Test
    void getLastEvent_throwsIndexOutOfBoundsWhenSizeGetMismatch() throws Exception {
        // Given: a custom List whose size() returns 1 but get(int) always throws IndexOutOfBoundsException
        List<StaxEvent> faultyList = new AbstractList<StaxEvent>() {

            @Override
            public StaxEvent get(int index) {
                throw new IndexOutOfBoundsException("Intentional mismatch");
            }

            @Override
            public int size() {
                // misleading size
                return 1;
            }
        };
        // Inject the faulty list via reflection
        Field listField = StaxEventRecorder.class.getDeclaredField("eventList");
        listField.setAccessible(true);
        listField.set(recorder, faultyList);
        // When / Then: getLastEvent should propagate the IndexOutOfBoundsException
        Executable call = recorder::getLastEvent;
        assertThrows(IndexOutOfBoundsException.class, call, "Expected IndexOutOfBoundsException due to size/get mismatch in internal list");
    }
}
