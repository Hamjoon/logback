package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import ch.qos.logback.core.joran.spi.JoranException;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StaxEventRecorder_getEventList_Test {

    private static Context context;

    private StaxEventRecorder recorder;

    @BeforeAll
    static void setupBeforeAll() {
        // A shared Context for all tests – ContextBase is a concrete implementation.
        context = new ContextBase();
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh recorder for each test to avoid cross‑test contamination.
        recorder = new StaxEventRecorder(context);
    }

    /**
     * The list returned by {@code getEventList()} must be the same object on every call.
     */
    @Test
    void testGetEventListReturnsSameInstance() {
        List<StaxEvent> firstCall = recorder.getEventList();
        List<StaxEvent> secondCall = recorder.getEventList();
        Assertions.assertSame(firstCall, secondCall, "getEventList() should return the same List instance on repeated calls");
    }

    /**
     * A newly constructed recorder should contain an empty event list.
     */
    @Test
    void testInitialEventListIsEmpty() {
        List<StaxEvent> events = recorder.getEventList();
        Assertions.assertNotNull(events, "Event list must not be null");
        Assertions.assertTrue(events.isEmpty(), "Event list should be empty before any recording");
    }

    /**
     * After processing a minimal XML document, the event list must be populated.
     * The test also confirms that the list returned before recording is the same
     * list that gets populated (i.e., the recorder does not replace the list reference).
     */
    @Test
    void testEventListIsPopulatedAfterRecording() throws Exception {
        // Minimal well‑formed XML – a single empty element.
        String xml = "<root/>";
        ByteArrayInputStream input = new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8));
        // Capture the list reference before recording.
        List<StaxEvent> before = recorder.getEventList();
        int sizeBefore = before.size();
        // Record events from the input stream.
        recorder.recordEvents(input);
        // The same list instance should now contain more elements.
        List<StaxEvent> after = recorder.getEventList();
        Assertions.assertSame(before, after, "The list reference must remain unchanged after recording");
        // At least one event (a start element) should have been added.
        Assertions.assertTrue(after.size() > sizeBefore, "Event list should contain more elements after recordEvents()");
    }

    /**
     * A newly constructed recorder should contain an empty event list.
     */
    @Test
    void testGetEventListInitiallyEmpty() {
        List<StaxEvent> events = recorder.getEventList();
        Assertions.assertNotNull(events, "Event list must not be null");
        Assertions.assertTrue(events.isEmpty(), "Event list should be empty before any recording");
    }

    /**
     * After processing a minimal XML document, the event list must be populated.
     * The test also confirms that the list reference does not change after recording.
     */
    @Test
    void testGetEventListAfterRecordingSimpleXml() throws Exception {
        // Minimal well‑formed XML – a single empty element.
        String xml = "<root/>";
        ByteArrayInputStream input = new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8));
        // Capture the list reference before recording.
        List<StaxEvent> before = recorder.getEventList();
        int sizeBefore = before.size();
        // Record events from the input stream.
        recorder.recordEvents(input);
        // The same list instance should now contain more elements.
        List<StaxEvent> after = recorder.getEventList();
        Assertions.assertSame(before, after, "The list reference must remain unchanged after recording");
        // At least one event (a start element) should have been added.
        Assertions.assertTrue(after.size() > sizeBefore, "Event list should contain more elements after recordEvents()");
    }

    /**
     * The list returned by {@code getEventList()} is a live mutable reference.
     * Adding an element to the returned list must affect the recorder's internal state.
     */
    @Test
    void testGetEventListReturnsLiveReference() {
        // Obtain the live list.
        List<StaxEvent> liveList = recorder.getEventList();
        // Create a mock StaxEvent and add it directly to the list.
        StaxEvent mockEvent = mock(StaxEvent.class);
        liveList.add(mockEvent);
        // Retrieve the list again and verify that the added event is present.
        List<StaxEvent> afterAdd = recorder.getEventList();
        Assertions.assertSame(liveList, afterAdd, "The list reference should stay the same after external modification");
        Assertions.assertTrue(afterAdd.contains(mockEvent), "Modifying the list returned by getEventList() must affect the recorder's internal state");
    }

    /**
     * Modifications performed on a copy of the list returned by {@code getEventList()}
     * must NOT affect the recorder's internal list.
     */
    @Test
    void testGetEventListIsUnmodifiableByCopy() {
        // Record a simple XML first so that the internal list is non‑empty.
        String xml = "<root/>";
        ByteArrayInputStream input = new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8));
        try {
            recorder.recordEvents(input);
        } catch (JoranException e) {
            Assertions.fail("Unexpected exception while recording events", e);
        }
        // Original list reference.
        List<StaxEvent> original = recorder.getEventList();
        int originalSize = original.size();
        // Create a shallow copy and mutate the copy.
        List<StaxEvent> copy = new ArrayList<>(original);
        StaxEvent anotherMock = mock(StaxEvent.class);
        // this should NOT affect the recorder's list.
        copy.add(anotherMock);
        // Verify that the recorder's internal list size is unchanged.
        Assertions.assertEquals(originalSize, recorder.getEventList().size(), "Changes to a copy of the list must not affect the recorder's internal list");
        Assertions.assertFalse(recorder.getEventList().contains(anotherMock), "The recorder's list should not contain elements added only to the copy");
    }
}
