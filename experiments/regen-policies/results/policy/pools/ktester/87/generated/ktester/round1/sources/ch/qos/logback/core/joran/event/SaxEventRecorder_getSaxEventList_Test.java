package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.JoranException;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.InputSource;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import java.io.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicReference;
import static org.mockito.Mockito.*;
import java.nio.charset.StandardCharsets;

@ExtendWith(MockitoExtension.class)
class SaxEventRecorder_getSaxEventList_Test {

    private static Context context;

    // -----------------------------------------------------------------
//     private static class StartEvent extends SaxEvent {
    }

//     private static class EndEvent extends SaxEvent {
    }

    @BeforeAll
    static void setupBeforeAll() {
        // A simple Context implementation used by SaxEventRecorder.
        context = new ContextBase();
    }

    /**
     * Verify that {@code getSaxEventList()} never returns {@code null}
     * even before any events have been recorded.
     */
    @Test
    void getSaxEventList_isNeverNull_beforeRecording() {
        SaxEventRecorder recorder = new SaxEventRecorder(context);
        List<SaxEvent> list = recorder.getSaxEventList();
        assertNotNull(list, "The sax event list should never be null");
        assertTrue(list.isEmpty(), "The list should be empty before any events are recorded");
    }

    /**
     * Record a very small XML document and check that the list is populated.
     */
    @Test
    void getSaxEventList_containsEvents_afterRecording() throws JoranException {
        String xml = "<root></root>";
        InputSource source = new InputSource(new StringReader(xml));
        SaxEventRecorder recorder = new SaxEventRecorder(context);
        recorder.recordEvents(source);
        List<SaxEvent> events = recorder.getSaxEventList();
        assertNotNull(events, "The sax event list must not be null after recording");
        assertFalse(events.isEmpty(), "The list should contain events after parsing a document");
        assertTrue(events.size() >= 4, "Expected at least 4 events (startDocument, startElement, endElement, endDocument)");
    }

    /**
     * The list returned by {@code getSaxEventList()} is the live internal list.
     * Mutating the returned list must affect the recorder's subsequent view.
     */
    @Test
    void getSaxEventList_isLiveReference() throws JoranException {
        String xml = "<a></a>";
        InputSource source = new InputSource(new StringReader(xml));
        SaxEventRecorder recorder = new SaxEventRecorder(context);
        recorder.recordEvents(source);
        List<SaxEvent> firstView = recorder.getSaxEventList();
        int originalSize = firstView.size();
        // Mutate the list directly.
        firstView.add(null);
        List<SaxEvent> secondView = recorder.getSaxEventList();
        assertEquals(originalSize + 1, secondView.size(), "The second view should reflect the mutation performed on the first view");
    }

    /**
     * The getter must return the exact internal list instance (identity check).
     */
    @Test
    void getSaxEventList_returnsSameInstance_multipleCalls() {
        SaxEventRecorder recorder = new SaxEventRecorder(context);
        List<SaxEvent> first = recorder.getSaxEventList();
        List<SaxEvent> second = recorder.getSaxEventList();
        List<SaxEvent> third = recorder.getSaxEventList();
        assertSame(first, second, "Second call should return the same list instance as the first");
        assertSame(first, third, "Third call should also return the same list instance");
    }

    /**
     * Adding a mock {@link SaxEvent} to the returned list must be reflected
     * in subsequent calls (live‑reference semantics).
     */
    @Test
    void getSaxEventList_mutableReference_reflectsExternalAdditions() {
        SaxEventRecorder recorder = new SaxEventRecorder(context);
        List<SaxEvent> list = recorder.getSaxEventList();
        SaxEvent mockEvent = mock(SaxEvent.class);
        list.add(mockEvent);
        List<SaxEvent> later = recorder.getSaxEventList();
        assertEquals(1, later.size(), "List size should be 1 after external addition");
        assertSame(mockEvent, later.get(0), "The added mock event should be present");
    }

    /**
     * Multiple calls to {@code recordEvents} must accumulate events in the same list.
     */
    @Test
    void multipleRecordings_accumulateEventsInSameList() throws JoranException {
        SaxEventRecorder recorder = new SaxEventRecorder(context);
        recorder.recordEvents(new InputSource(new StringReader("<a/>")));
        int sizeAfterFirst = recorder.getSaxEventList().size();
        recorder.recordEvents(new InputSource(new StringReader("<b/>")));
        int sizeAfterSecond = recorder.getSaxEventList().size();
        assertTrue(sizeAfterSecond > sizeAfterFirst, "Size after second recording should be larger, indicating accumulation");
        assertSame(recorder.getSaxEventList(), recorder.getSaxEventList(), "The list reference must stay the same across recordings");
    }

    /**
     * When parsing malformed XML, {@code recordEvents} throws {@link JoranException},
     * but {@code getSaxEventList()} must still return a non‑null list.
     */
    @Test
    void exceptionDuringParsing_stillReturnsNonNullList() {
        SaxEventRecorder recorder = new SaxEventRecorder(context);
        InputSource malformed = new InputSource(new StringReader("<root><unclosed>"));
        assertThrows(JoranException.class, () -> recorder.recordEvents(malformed), "Parsing malformed XML should raise JoranException");
        List<SaxEvent> list = recorder.getSaxEventList();
        assertNotNull(list, "Even after a parsing exception the list must not be null");
    }

    /**
     * Removing an element via an iterator obtained from the list must affect the internal list.
     */
    @Test
    void iteratorRemoval_affectsInternalList() throws JoranException {
        SaxEventRecorder recorder = new SaxEventRecorder(context);
        recorder.recordEvents(new InputSource(new StringReader("<root/>")));
        List<SaxEvent> list = recorder.getSaxEventList();
        int originalSize = list.size();
        Iterator<SaxEvent> it = list.iterator();
        assertTrue(it.hasNext(), "Iterator should have at least one element");
        it.next();
        it.remove();
        assertEquals(originalSize - 1, recorder.getSaxEventList().size(), "After iterator.remove() the internal list size must decrease");
    }

    /**
     * Clearing the list returned by the getter empties the internal collection.
     */
    @Test
    void clearReturnedListEmptiesInternalCollection() throws JoranException {
        SaxEventRecorder recorder = new SaxEventRecorder(context);
        recorder.recordEvents(new InputSource(new StringReader("<root/>")));
        List<SaxEvent> list = recorder.getSaxEventList();
        assertFalse(list.isEmpty(), "List should contain events before clearing");
        list.clear();
        assertTrue(recorder.getSaxEventList().isEmpty(), "After clearing, subsequent calls must return an empty list");
    }

    /**
     * Verify that the order of events in the list matches the chronological order
     * of SAX callbacks for a known XML structure.
     */
//     @Test
//     void eventOrderMatchesParsingSequence() throws JoranException {
//         String xml = "<root><child/></root>";
//         SaxEventRecorder recorder = new SaxEventRecorder(context);
//         recorder.recordEvents(new InputSource(new StringReader(xml)));
//         List<SaxEvent> events = recorder.getSaxEventList();
//         assertTrue(events.size() >= 6, "Expected at least 6 events for the sample XML");
//         // The first event should be a startDocument, the last an endDocument.
//         assertTrue(events.get(0) instanceof SaxEventRecorder.StartEvent, "First event should be startDocument");
//         assertTrue(events.get(events.size() - 1) instanceof SaxEventRecorder.EndEvent, "Last event should be endDocument");
//     }

    /**
     * Concurrency test: multiple threads call {@code getSaxEventList()} concurrently
     * after parsing is complete. No exceptions should be thrown and all threads
     * must receive the same list reference.
     */
    @Test
    void concurrentAccess_multipleThreadsSameReference() throws JoranException, InterruptedException {
        SaxEventRecorder recorder = new SaxEventRecorder(context);
        recorder.recordEvents(new InputSource(new StringReader("<root><child/></root>")));
        Callable<List<SaxEvent>> task = recorder::getSaxEventList;
        int threadCount = 10;
        ExecutorService exec = Executors.newFixedThreadPool(threadCount);
        List<Future<List<SaxEvent>>> futures = new ArrayList<>();
        for (int i = 0; i < threadCount; i++) {
            futures.add(exec.submit(task));
        }
        exec.shutdown();
        assertTrue(exec.awaitTermination(5, TimeUnit.SECONDS), "Executor should finish in time");
        List<SaxEvent> reference = recorder.getSaxEventList();
        for (Future<List<SaxEvent>> f : futures) {
            try {
                List<SaxEvent> result = f.get();
                assertSame(reference, result, "All threads must receive the identical list instance");
            } catch (ExecutionException e) {
                fail("Unexpected exception from concurrent getter: " + e.getCause());
            }
        }
    }

    /**
     * While a large XML is being parsed, another thread repeatedly reads the list.
     * The test ensures no {@link ConcurrentModificationException} is thrown and
     * that observed list sizes are non‑decreasing.
     */
    @Test
    void concurrentModificationDuringRecording_noCME() throws Exception {
        int itemCount = 200;
        StringBuilder sb = new StringBuilder();
        sb.append("<root>");
        for (int i = 0; i < itemCount; i++) {
            sb.append("<item/>");
        }
        sb.append("</root>");
        byte[] xmlBytes = sb.toString().getBytes(StandardCharsets.UTF_8);
        InputStream xmlStream = new ByteArrayInputStream(xmlBytes);
        SaxEventRecorder recorder = new SaxEventRecorder(context);
        Thread parsingThread = new Thread(() -> {
            try {
                recorder.recordEvents(xmlStream);
            } catch (JoranException e) {
                throw new RuntimeException(e);
            }
        });
        AtomicReference<Throwable> asyncError = new AtomicReference<>(null);
        Thread readerThread = new Thread(() -> {
            int lastSize = -1;
            try {
                long end = System.currentTimeMillis() + 3000;
                while (System.currentTimeMillis() < end) {
                    List<SaxEvent> list = recorder.getSaxEventList();
                    int size = list.size();
                    if (size < lastSize) {
                        asyncError.set(new AssertionError("List size decreased from " + lastSize + " to " + size));
                        break;
                    }
                    lastSize = size;
                    Thread.sleep(10);
                }
            } catch (Throwable t) {
                asyncError.set(t);
            }
        });
        parsingThread.start();
        readerThread.start();
        parsingThread.join();
        readerThread.join();
        if (asyncError.get() != null) {
            fail("Concurrent read during parsing failed: " + asyncError.get().getMessage(), asyncError.get());
        }
        // Expected size: startDocument + (startElement + endElement) per item + endDocument
        int expectedSize = 1 + itemCount * 2 + 1;
        assertEquals(expectedSize, recorder.getSaxEventList().size(), "Final list size should match expected number of events");
    }

    /**
     * Parsing a large XML (1000 items) should produce the exact number of events.
     */
//     @Test
//     void largeXml_parsingProducesExpectedNumberOfEvents() throws JoranException {
//         int itemCount = 1000;
//         StringBuilder sb = new StringBuilder();
//         sb.append("<root>");
//         for (int i = 0; i < itemCount; i++) {
//             sb.append("<item/>");
//         }
//         sb.append("</root>");
//         String xml = sb.toString();
//         SaxEventRecorder recorder = new SaxEventRecorder(context);
//         recorder.recordEvents(new InputSource(new StringReader(xml)));
//         List<SaxEvent> events = recorder.getSaxEventList();
//         // Expected size: startDocument + (startElement + endElement) per item + endDocument
//         int expected = 1 + itemCount * 2 + 1;
//         assertEquals(expected, events.size(), "Large XML should generate exactly " + expected + " events");
//         assertTrue(events.get(0) instanceof SaxEventRecorder.StartEvent, "First event should be startDocument");
//         assertTrue(events.get(events.size() - 1) instanceof SaxEventRecorder.EndEvent, "Last event should be endDocument");
//     }
}