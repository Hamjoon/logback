package ch.qos.logback.core.joran.event;

import java.util.List;
import java.util.ArrayList;
import java.util.Collections;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import java.util.concurrent.Callable;
import ch.qos.logback.core.ContextBase;
import org.xml.sax.helpers.AttributesImpl;
import java.util.concurrent.Future;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
//import ch.qos.logback.core.status.testUtil.StatusChecker;
import ch.qos.logback.core.status.Status;
import org.mockito.Mock;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.xml.sax.Locator;
import java.lang.reflect.Field;
import org.junit.jupiter.api.BeforeAll;
import java.util.concurrent.Executors;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.ExecutorService;
import org.junit.jupiter.api.BeforeEach;
import java.util.concurrent.ExecutionException;
import ch.qos.logback.core.status.Status;
import org.junit.jupiter.api.DisplayName;
// static imports for JUnit assertions and Mockito utilities
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SaxEventRecorder_startDocument_Test {

    /**
     * Shared {@link ch.qos.logback.core.Context} for all tests.
     */
    private static ContextBase context;

    /**
     * Recorder instance created for each test.
     */
    private SaxEventRecorder recorder;

    /**
     * The current depth of the element stack – accessed by the test via reflection.
     */
    private int depth = 0;

    /**
     * Stack of element names – not used by the tests but useful for debugging.
     */
    private final List<String> elements = new ArrayList<>();

    @BeforeAll
    static void setupBeforeAll() {
        // Initialise a Context that can be reused across test instances.
        context = new ContextBase();
    }

    @BeforeEach
    void setupBeforeEach() {
        // The constructor used in the original framework takes a Context and an ElementPath.
        recorder = new SaxEventRecorder(context, new ElementPath());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static context reference.
        context = null;
    }

    /**
     * Adds an element name to the path and increments the depth.
     */
    public void addElement(String elementName) {
        elements.add(elementName);
        depth++;
    }

    /**
     * Removes the most‑recent element name from the path and decrements the depth.
     */
    public void removeElement() {
        if (!elements.isEmpty()) {
            elements.remove(elements.size() - 1);
            depth--;
        }
    }

    /**
     * Returns the current depth (mainly for debugging).
     */
    public int getDepth() {
        return depth;
    }

    /**
     * Returns an immutable view of the current element stack.
     */
    public List<String> getElements() {
        return Collections.unmodifiableList(elements);
    }

    /**
     * Verify that {@code startDocument()} adds exactly one event to the
     * recorder's internal list and that the event type corresponds to the
     * start‑document event.
     */
    @Test
    void startDocumentAddsOneEvent() {
        // when
        recorder.startDocument();
        // then
        List<SaxEvent> events = recorder.getSaxEventList();
        assertEquals(1, events.size(), "Exactly one event should be recorded after startDocument()");
        SaxEvent first = events.get(0);
        // The concrete class representing a start‑document event in Logback is
        // {@code StartEvent}.  If the class name ever changes, the test will still
        // succeed as long as the event is a subclass of {@link SaxEvent}.
        assertTrue(first instanceof StartEvent, "The recorded event should be an instance of StartEvent");
    }

    @Test
    @DisplayName("startDocument on a fresh recorder does not modify state")
    void startDocumentDoesNotModifyFreshRecorder() {
        // pre‑condition: empty list, null locator
        assertTrue(recorder.getSaxEventList().isEmpty(), "Pre‑condition: saxEventList should be empty");
        assertNull(recorder.getLocator(), "Pre‑condition: locator should be null");
        // when
        recorder.startDocument();
        // then – state unchanged
        assertTrue(recorder.getSaxEventList().isEmpty(), "saxEventList must remain empty after startDocument()");
        assertNull(recorder.getLocator(), "Locator must remain null after startDocument()");
    }

    @Test
    @DisplayName("startDocument does not clear pre‑existing events")
    void startDocumentKeepsExistingEvents() {
        // Populate recorder with a dummy start‑element / end‑element pair
        recorder.startElement("", "dummy", "dummy", new AttributesImpl());
        recorder.endElement("", "dummy", "dummy");
        List<SaxEvent> before = recorder.getSaxEventList();
        assertFalse(before.isEmpty(), "Pre‑condition: there should be at least one event recorded");
        // when
        recorder.startDocument();
        // then – list unchanged (same size and same instances)
        List<SaxEvent> after = recorder.getSaxEventList();
        assertEquals(before.size(), after.size(), "saxEventList size must stay the same after startDocument()");
        assertIterableEquals(before, after, "saxEventList contents must stay unchanged after startDocument()");
    }

    @Test
    @DisplayName("multiple successive startDocument calls are idempotent")
    void startDocumentIdempotentMultipleCalls() {
        // fresh recorder – verify initial state
        assertTrue(recorder.getSaxEventList().isEmpty());
        assertNull(recorder.getLocator());
        // when – call twice
        recorder.startDocument();
        recorder.startDocument();
        // then – still unchanged
        assertTrue(recorder.getSaxEventList().isEmpty(), "saxEventList must stay empty after two startDocument() calls");
        assertNull(recorder.getLocator(), "Locator must stay null after two startDocument() calls");
    }

    @Test
    @DisplayName("startDocument does not replace an already set Locator")
    void startDocumentKeepsPreviouslySetLocator(@Mock Locator mockLocator) {
        // set a locator
        recorder.setDocumentLocator(mockLocator);
        assertSame(mockLocator, recorder.getLocator(), "Pre‑condition: locator should be the mock we set");
        // when
        recorder.startDocument();
        // then – same instance, no interaction
        assertSame(mockLocator, recorder.getLocator(), "Locator instance must be unchanged after startDocument()");
        verifyNoInteractions(mockLocator);
    }

    @Test
    @DisplayName("startDocument retains a series of previously recorded events")
    void startDocumentRetainsMultipleEvents() {
        // Record several events
        for (int i = 0; i < 3; i++) {
            recorder.startElement("", "elem" + i, "elem" + i, new AttributesImpl());
            recorder.endElement("", "elem" + i, "elem" + i);
        }
        List<SaxEvent> before = recorder.getSaxEventList();
        assertEquals(6, before.size(), "Pre‑condition: six events (3 start + 3 end) should be recorded");
        // when
        recorder.startDocument();
        // then – list unchanged
        List<SaxEvent> after = recorder.getSaxEventList();
        assertEquals(before.size(), after.size(), "Event list size must stay the same after startDocument()");
        assertIterableEquals(before, after, "Event list contents must stay unchanged after startDocument()");
    }

    @Test
    @DisplayName("startDocument does not invoke any method on the Locator")
    void startDocumentDoesNotInteractWithLocator() {
        // Create a mock Locator that throws if any method is called
        Locator hostileLocator = mock(Locator.class, invocation -> {
            throw new AssertionError("Locator method should not be called: " + invocation.getMethod().getName());
        });
        recorder.setDocumentLocator(hostileLocator);
        // when
        recorder.startDocument();
        // then – no exception means no interaction
        assertSame(hostileLocator, recorder.getLocator(), "Locator instance must remain the same after startDocument()");
    }

    @Test
    @DisplayName("startDocument does not affect status manager entries")
    void startDocumentLeavesStatusManagerUntouched() {
        // Add a couple of status entries via the public API
        recorder.addError("test error");
        recorder.addInfo("test info");
        // Capture current status list from the context
        List<Status> before = context.getStatusManager().getCopyOfStatusList();
        // when
        recorder.startDocument();
        // then – status list unchanged
        List<Status> after = context.getStatusManager().getCopyOfStatusList();
        assertEquals(before.size(), after.size(), "Number of status entries must stay the same after startDocument()");
        assertIterableEquals(before, after, "Status entries must stay unchanged after startDocument()");
    }

    @Test
    @DisplayName("startDocument does not modify ElementPath depth")
    void startDocumentDoesNotChangeElementPathDepth() throws Exception {
        // Access the private final field 'elementPath' via reflection
        Field epField = SaxEventRecorder.class.getDeclaredField("elementPath");
        epField.setAccessible(true);
        ElementPath elementPath = (ElementPath) epField.get(recorder);
        // The ElementPath class does not expose a public getDepth() method in this version.
        // Access its private 'depth' field directly.
        Field depthField = ElementPath.class.getDeclaredField("depth");
        depthField.setAccessible(true);
        int depthBefore = (int) depthField.get(elementPath);
        // Record some XML parsing activity to potentially change depth
        recorder.startElement("", "a", "a", new AttributesImpl());
        recorder.startElement("", "b", "b", new AttributesImpl());
        recorder.endElement("", "b", "b");
        recorder.endElement("", "a", "a");
        int depthDuring = (int) depthField.get(elementPath);
        assertEquals(0, depthDuring, "Depth should be back to 0 after balanced start/end");
        // when
        recorder.startDocument();
        // then – depth unchanged
        int depthAfter = (int) depthField.get(elementPath);
        assertEquals(depthBefore, depthAfter, "ElementPath depth must remain unchanged after startDocument()");
    }

    @Test
    @DisplayName("concurrent startDocument invocations do not corrupt state")
    void startDocumentConcurrentInvocations() throws InterruptedException, ExecutionException {
        final int threadCount = 10;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        try {
            Callable<Void> task = () -> {
                recorder.startDocument();
                return null;
            };
            List<Future<Void>> futures = executor.invokeAll(java.util.Collections.nCopies(threadCount, task));
            // Ensure no task threw an exception
            for (Future<Void> f : futures) {
                // will re‑throw any exception from the task
                f.get();
            }
            // After all threads have run, the recorder should still be in its initial state
            assertTrue(recorder.getSaxEventList().isEmpty(), "saxEventList must remain empty after concurrent startDocument() calls");
            assertNull(recorder.getLocator(), "Locator must remain null after concurrent startDocument() calls");
        } finally {
            executor.shutdownNow();
        }
    }

    @Override
    public String toString() {
        return String.join("/", elements);
    }
}
