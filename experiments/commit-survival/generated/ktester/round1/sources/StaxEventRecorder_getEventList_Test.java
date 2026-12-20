package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.JoranException;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.concurrent.*;
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class StaxEventRecorder_getEventList_Test {

    private static Context context;

    @BeforeAll
    static void setupBeforeAll() {
        // a shared Context for all tests – ContextBase is a concrete implementation
        context = new ContextBase();
    }

    /**
     * Uses reflection to set the private {@code eventList} field.
     */
    private void setInternalEventList(StaxEventRecorder recorder, List<StaxEvent> list) throws Exception {
        Field f = StaxEventRecorder.class.getDeclaredField("eventList");
        f.setAccessible(true);
        f.set(recorder, list);
    }

    /**
     * Creates a minimal {@link StaxEvent} instance using the public constructor
     * (the concrete implementation is package‑private, but the constructor is
     * visible to tests in the same package).
     */
    private StaxEvent createDummyEvent(String name) {
        // The name is not used – the mock only needs to be a distinct instance.
        return Mockito.mock(StaxEvent.class);
    }

    /**
     * Verify that a newly created recorder returns an empty, non‑null list.
     */
    @Test
    void testGetEventListInitiallyEmpty() {
        StaxEventRecorder recorder = new StaxEventRecorder(context);
        List<StaxEvent> list = recorder.getEventList();
        assertNotNull(list, "The event list should never be null");
        assertTrue(list.isEmpty(), "The event list of a fresh recorder must be empty");
    }

    /**
     * Verify that {@code getEventList()} always returns the same list instance.
     */
    @Test
    void testGetEventListReturnsSameInstance() {
        StaxEventRecorder recorder = new StaxEventRecorder(context);
        List<StaxEvent> firstCall = recorder.getEventList();
        List<StaxEvent> secondCall = recorder.getEventList();
        assertSame(firstCall, secondCall, "Subsequent calls must return the same list instance");
    }

    /**
     * Verify that modifications performed on the list returned by {@code getEventList()}
     * affect the recorder's internal collection.
     */
    @Test
    void testListIsModifiableAndReflectedInRecorder() {
        StaxEventRecorder recorder = new StaxEventRecorder(context);
        List<StaxEvent> list = recorder.getEventList();
        StaxEvent dummyEvent = createDummyEvent("dummy");
        list.add(dummyEvent);
        // The recorder should now report a size of 1 and contain the same object
        assertEquals(1, recorder.getEventList().size(), "Recorder should reflect added element");
        assertSame(dummyEvent, recorder.getEventList().get(0), "The stored event must be the one added");
    }

    /**
     * Record a very small XML document and ensure that the returned list contains events.
     * The exact number of events depends on the internal implementation, but it must be > 0.
     */
    @Test
    void testGetEventListAfterRecordingSimpleXml() throws JoranException {
        // Very small XML – a root element with a child that has an attribute and text.
        String xml = "<root><child name=\"John\">Hello</child></root>";
        InputStream is = new ByteArrayInputStream(xml.getBytes());
        StaxEventRecorder recorder = new StaxEventRecorder(context);
        recorder.recordEvents(is);
        List<StaxEvent> events = recorder.getEventList();
        assertNotNull(events, "Event list must not be null after recording");
        assertFalse(events.isEmpty(), "Event list should contain at least one event after parsing XML");
        // Basic sanity checks on the first few events (StartEvent for <root>, StartEvent for <child>, etc.)
        // We only assert the type to avoid coupling to the exact number of events.
        assertTrue(events.get(0) instanceof StartEvent, "First event should be a StartEvent for the root element");
        assertTrue(events.get(1) instanceof StartEvent, "Second event should be a StartEvent for the child element");
        assertTrue(events.get(2) instanceof BodyEvent, "Third event should be a BodyEvent for the text node");
    }

    /**
     * Retrieves the private {@code eventList} field via reflection.
     */
    @SuppressWarnings("unchecked")
    private List<StaxEvent> getInternalEventList(StaxEventRecorder recorder) throws Exception {
        Field f = StaxEventRecorder.class.getDeclaredField("eventList");
        f.setAccessible(true);
        return (List<StaxEvent>) f.get(recorder);
    }

    @Test
    @DisplayName("Inject a mock StaxEvent via reflection and verify visibility")
    void testInjectEventViaReflection() throws Exception {
        StaxEventRecorder recorder = new StaxEventRecorder(context);
        List<StaxEvent> injected = new java.util.ArrayList<>();
        StaxEvent dummy = createDummyEvent("injected");
        injected.add(dummy);
        setInternalEventList(recorder, injected);
        List<StaxEvent> returned = recorder.getEventList();
        assertSame(injected, returned, "Returned list must be the same instance injected via reflection");
        assertEquals(1, returned.size(), "Injected list should contain exactly one element");
        assertSame(dummy, returned.get(0), "The element must be the injected dummy event");
    }

    @Test
    @DisplayName("getEventList() never returns null after multiple invocations or clear")
    void testNeverReturnsNullEvenAfterClear() {
        StaxEventRecorder recorder = new StaxEventRecorder(context);
        // first call
        assertNotNull(recorder.getEventList());
        // clear the list
        recorder.getEventList().clear();
        assertNotNull(recorder.getEventList(), "List must still be non‑null after clear");
        assertTrue(recorder.getEventList().isEmpty(), "List should be empty after clear");
    }

    @Test
    @DisplayName("Simple empty element '<root/>' yields exactly two events")
    void testRecordEventsEmptyElement() throws JoranException {
        String xml = "<root/>";
        InputStream is = new ByteArrayInputStream(xml.getBytes());
        StaxEventRecorder recorder = new StaxEventRecorder(context);
        recorder.recordEvents(is);
        List<StaxEvent> events = recorder.getEventList();
        assertNotNull(events, "Event list must not be null after recording");
        assertEquals(2, events.size(), "Empty element should produce a Start and End event");
        assertTrue(events.get(0) instanceof StartEvent, "First event should be a StartEvent");
        assertTrue(events.get(1) instanceof EndEvent, "Second event should be an EndEvent");
    }

    @Test
    @DisplayName("Element with character data produces three events (Start, Body, End)")
    void testRecordEventsWithText() throws JoranException {
        String xml = "<root>text</root>";
        InputStream is = new ByteArrayInputStream(xml.getBytes());
        StaxEventRecorder recorder = new StaxEventRecorder(context);
        recorder.recordEvents(is);
        List<StaxEvent> events = recorder.getEventList();
        assertNotNull(events);
        assertEquals(3, events.size(), "Element with text should produce three events");
        assertTrue(events.get(0) instanceof StartEvent, "First event must be StartEvent");
        assertTrue(events.get(1) instanceof BodyEvent, "Second event must be BodyEvent (character data)");
        assertTrue(events.get(2) instanceof EndEvent, "Third event must be EndEvent");
    }

    @Test
    @DisplayName("Malformed XML propagates JoranException and leaves list empty")
    void testRecordEventsMalformedXml() {
        String malformed = "<root><unclosed>";
        InputStream is = new ByteArrayInputStream(malformed.getBytes());
        StaxEventRecorder recorder = new StaxEventRecorder(context);
        assertThrows(JoranException.class, () -> recorder.recordEvents(is), "Malformed XML must cause JoranException");
        // after exception the internal list should remain empty
        List<StaxEvent> events = recorder.getEventList();
        assertNotNull(events);
        assertTrue(events.isEmpty(), "Event list must stay empty after a failed parsing");
    }

    @Test
    @DisplayName("Calling clear() on the returned list empties the internal collection")
    void testClearExternalOperation() {
        StaxEventRecorder recorder = new StaxEventRecorder(context);
        // add a dummy element first
        recorder.getEventList().add(createDummyEvent("toBeCleared"));
        assertEquals(1, recorder.getEventList().size());
        // clear via external reference
        List<StaxEvent> external = recorder.getEventList();
        external.clear();
        // verify same instance and emptiness
        assertSame(external, recorder.getEventList(), "Both references must point to the same list");
        assertTrue(recorder.getEventList().isEmpty(), "List should be empty after clear");
    }

    @Test
    @DisplayName("List accepts null entries")
    void testAddNullElement() {
        StaxEventRecorder recorder = new StaxEventRecorder(context);
        List<StaxEvent> list = recorder.getEventList();
        list.add(null);
        assertEquals(1, list.size(), "List size should increase after adding null");
        assertNull(list.get(0), "First element must be null");
    }

    @Test
    @DisplayName("All calls to getEventList() return the identical List object")
    void testIdentityAcrossCalls() {
        StaxEventRecorder recorder = new StaxEventRecorder(context);
        List<StaxEvent> first = recorder.getEventList();
        List<StaxEvent> second = recorder.getEventList();
        List<StaxEvent> third = recorder.getEventList();
        assertSame(first, second);
        assertSame(second, third);
    }

    @Test
    @DisplayName("Concurrent threads see the same list and final size reflects all additions")
    void testThreadSafetyVisibility() throws Exception {
        StaxEventRecorder recorder = new StaxEventRecorder(context);
        ExecutorService exec = Executors.newFixedThreadPool(2);
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        Runnable task = () -> {
            ready.countDown();
            try {
                start.await();
                recorder.getEventList().add(createDummyEvent(Thread.currentThread().getName()));
            } catch (InterruptedException ignored) {
            }
        };
        exec.submit(task);
        exec.submit(task);
        // both threads are ready
        ready.await();
        // let them run
        start.countDown();
        exec.shutdown();
        assertTrue(exec.awaitTermination(2, TimeUnit.SECONDS), "Threads should finish quickly");
        List<StaxEvent> list = recorder.getEventList();
        assertEquals(2, list.size(), "Both threads added one element each");
        // Ensure both elements are present (order not important)
        assertNotNull(list.get(0));
        assertNotNull(list.get(1));
    }

    @Test
    @DisplayName("If internal eventList is set to null, getEventList() throws NPE")
    void testNullInternalListThrowsNPE() throws Exception {
        StaxEventRecorder recorder = new StaxEventRecorder(context);
        // force the private field to null
        setInternalEventList(recorder, null);
        assertThrows(NullPointerException.class, recorder::getEventList, "Calling getEventList() when internal list is null must throw NPE");
    }

    @Test
    @DisplayName("After parsing, the returned list can still be modified")
    void testListModifiableAfterParsing() throws JoranException {
        String xml = "<root><child/></root>";
        InputStream is = new ByteArrayInputStream(xml.getBytes());
        StaxEventRecorder recorder = new StaxEventRecorder(context);
        recorder.recordEvents(is);
        List<StaxEvent> list = recorder.getEventList();
        int originalSize = list.size();
        list.add(createDummyEvent("extra"));
        assertEquals(originalSize + 1, recorder.getEventList().size(), "Modifications after parsing must affect the internal list");
    }
}
