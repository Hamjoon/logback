package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.jupiter.api.*;
import java.io.ByteArrayInputStream;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.stream.Stream;
import static org.mockito.Mockito.mock;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SaxEventRecorder_getLastEvent_Test {

    private ContextBase context;

    private SaxEventRecorder recorder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh Context and SaxEventRecorder for each test
        context = new ContextBase();
        // Use the constructor that takes a Context; it creates its own ElementPath internally
        recorder = new SaxEventRecorder(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing specific to clean up; the recorder will be GC‑ed after each test
        recorder = null;
        context = null;
    }

    /**
     * Helper that injects a custom list into the recorder using reflection.
     */
    private void injectSaxEventList(List<SaxEvent> list) throws Exception {
        Field f = SaxEventRecorder.class.getDeclaredField("saxEventList");
        f.setAccessible(true);
        f.set(recorder, list);
    }

    private static Stream<Arguments> provideSimpleScenarios() {
        SaxEvent evA = mock(SaxEvent.class);
        SaxEvent evB = mock(SaxEvent.class);
        return Stream.of(Arguments.of("Empty list → null", new ArrayList<>(), null), Arguments.of("Single element → that element", new ArrayList<SaxEvent>() {

            {
                add(evA);
            }
        }, evA), Arguments.of("Two elements → second element", new ArrayList<SaxEvent>() {

            {
                add(evA);
                add(evB);
            }
        }, evB));
    }

    /**
     * Verify that {@code getLastEvent()} returns {@code null} when no events have been recorded.
     */
    @Test
    void getLastEventReturnsNullWhenListIsEmpty() {
        // The recorder has just been created – its internal list is empty
        assertNull(recorder.getLastEvent(), "Expected getLastEvent() to return null when no events have been recorded");
    }

    /**
     * Verify that {@code getLastEvent()} returns the last element of the internal list after
     * some SAX events have been recorded.
     */
    @Test
    void getLastEventReturnsLastRecordedEvent() throws Exception {
        // A tiny XML document that will generate a few SAX events
        String xml = "<root><child/></root>";
        ByteArrayInputStream bais = new ByteArrayInputStream(xml.getBytes());
        // Record the events – this populates the internal saxEventList
        recorder.recordEvents(bais);
        // Retrieve the full list for verification
        List<SaxEvent> eventList = recorder.getSaxEventList();
        assertFalse(eventList.isEmpty(), "The event list should contain at least one event after parsing");
        // The method under test
        SaxEvent lastEvent = recorder.getLastEvent();
        // The last event returned by the method must be the same instance that sits at the end of the list
        assertNotNull(lastEvent, "The last event should not be null after parsing");
        assertSame(eventList.get(eventList.size() - 1), lastEvent, "getLastEvent() should return the last element of the internal list");
    }

    /**
     * Verify that {@code getLastEvent()} works correctly when the recorder is constructed with a
     * custom {@link ElementPath}. The behaviour of the method does not depend on the element path,
     * but this test ensures that the constructor variant does not break the logic.
     */
    @Test
    void getLastEventWithCustomElementPath() throws Exception {
        // Use a custom (empty) ElementPath instance
        ElementPath customPath = new ElementPath();
        recorder = new SaxEventRecorder(context, customPath);
        // No events yet – should be null
        assertNull(recorder.getLastEvent());
        // Record a simple XML document
        String xml = "<a><b/></a>";
        ByteArrayInputStream bais = new ByteArrayInputStream(xml.getBytes());
        recorder.recordEvents(bais);
        List<SaxEvent> eventList = recorder.getSaxEventList();
        assertFalse(eventList.isEmpty());
        // The last event should match the list's last element
        assertSame(eventList.get(eventList.size() - 1), recorder.getLastEvent());
    }

    /**
     * Group: getLastEvent - empty list
     */
    @Test
    void getLastEvent_EmptyList_ReturnsNull() throws Exception {
        // Ensure the internal list is an empty ArrayList
        injectSaxEventList(new ArrayList<>());
        assertNull(recorder.getLastEvent(), "When the internal saxEventList is empty, getLastEvent() should return null.");
    }

    /**
     * Group: getLastEvent - single element
     */
    @Test
    void getLastEvent_SingleElement_ReturnsThatElement() throws Exception {
        SaxEvent eventA = mock(SaxEvent.class);
        List<SaxEvent> list = new ArrayList<>();
        list.add(eventA);
        injectSaxEventList(list);
        SaxEvent result = recorder.getLastEvent();
        assertNotNull(result, "Result must not be null when a single element exists");
        assertSame(eventA, result, "After adding a single SaxEvent, getLastEvent() must return that event.");
    }

    /**
     * Group: getLastEvent - multiple elements
     */
    @Test
    void getLastEvent_MultipleElements_ReturnsLast() throws Exception {
        SaxEvent eventA = mock(SaxEvent.class);
        SaxEvent eventB = mock(SaxEvent.class);
        SaxEvent eventC = mock(SaxEvent.class);
        List<SaxEvent> list = new ArrayList<>();
        list.add(eventA);
        list.add(eventB);
        list.add(eventC);
        injectSaxEventList(list);
        SaxEvent result = recorder.getLastEvent();
        assertSame(eventC, result, "After adding three SaxEvents, getLastEvent() should return the third (last) event.");
    }

    /**
     * Group: getLastEvent - after adding two elements
     */
    @Test
    void getLastEvent_TwoElements_ReturnsSecond() throws Exception {
        SaxEvent eventA = mock(SaxEvent.class);
        SaxEvent eventB = mock(SaxEvent.class);
        List<SaxEvent> list = new ArrayList<>();
        list.add(eventA);
        list.add(eventB);
        injectSaxEventList(list);
        SaxEvent result = recorder.getLastEvent();
        assertSame(eventB, result, "Add two distinct SaxEvent objects and verify that getLastEvent() returns the second (most recent) event.");
    }

    /**
     * Group: getLastEvent - after adding many elements (1000)
     */
    @Test
    void getLastEvent_ThousandElements_ReturnsThousandth() throws Exception {
        List<SaxEvent> list = new ArrayList<>();
        SaxEvent last = null;
        for (int i = 1; i <= 1000; i++) {
            SaxEvent ev = mock(SaxEvent.class);
            // Optionally, you could configure the mock to return its id via a stub,
            // but reference equality is sufficient for this test.
            list.add(ev);
            if (i == 1000) {
                last = ev;
            }
        }
        injectSaxEventList(list);
        SaxEvent result = recorder.getLastEvent();
        assertSame(last, result, "populate the saxEventList with 1,000 sequential SaxEvent instances and confirm that getLastEvent() returns the 1,000th event.");
    }

    /**
     * Group: getLastEvent - list contains null as last element
     */
    @Test
    void getLastEvent_LastElementIsNull_ReturnsNull() throws Exception {
        SaxEvent eventA = mock(SaxEvent.class);
        List<SaxEvent> list = new ArrayList<>();
        list.add(eventA);
        // explicitly insert a null as the last entry
        list.add(null);
        injectSaxEventList(list);
        assertNull(recorder.getLastEvent(), "When the last entry of saxEventList is null, getLastEvent() should return null without throwing.");
    }

    /**
     * Group: getLastEvent - null internal list
     */
    @Test
    void getLastEvent_NullInternalList_ThrowsNPE() throws Exception {
        // Force the private field to null
        Field f = SaxEventRecorder.class.getDeclaredField("saxEventList");
        f.setAccessible(true);
        f.set(recorder, null);
        // The method dereferences the list without a null‑check, so a NPE is expected
        assertThrows(NullPointerException.class, () -> recorder.getLastEvent(), "If saxEventList is null, getLastEvent() should throw NullPointerException.");
    }

    /**
     * Demonstrates a parameterized approach for the simple empty / single / two element cases.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideSimpleScenarios")
    void getLastEvent_Parameterized(String description, List<SaxEvent> prepopulated, SaxEvent expected) throws Exception {
        injectSaxEventList(prepopulated);
        SaxEvent actual = recorder.getLastEvent();
        assertSame(expected, actual, description);
    }
}