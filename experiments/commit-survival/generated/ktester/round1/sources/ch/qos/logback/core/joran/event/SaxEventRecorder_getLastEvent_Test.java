package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
// added import for Mockito
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class SaxEventRecorder_getLastEvent_Test {

    /**
     * The Logback context used by the recorder.
     */
    private static Context context;

    /**
     * The recorder under test.
     */
    private SaxEventRecorder recorder;

    /**
     * Reflection handle to the private {@code saxEventList} field.
     */
    private static Field saxEventListField;

    @BeforeAll
    static void setupBeforeAll()throws Exception {
        // a simple Context implementation provided by Logback
        context = new ContextBase();
        // obtain the private field once – it will be reused in every test
        saxEventListField = SaxEventRecorder.class.getDeclaredField("saxEventList");
        saxEventListField.setAccessible(true);
    }

    @BeforeEach
    void setupBeforeEach() {
        // use the constructor that only needs a Context – it creates an empty ElementPath
        recorder = new SaxEventRecorder(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // clear references – not strictly required but keeps the test tidy
        recorder = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        context = null;
    }

    /**
     * Helper to replace the internal list with a supplied one (via reflection).
     */
    private void injectList(List<SaxEvent> list) throws IllegalAccessException {
        saxEventListField.set(recorder, list);
    }

    /**
     * Populate the recorder's internal list with the given elements using reflection.
     */
    private void populateList(SaxEvent... events) throws IllegalAccessException {
        List<SaxEvent> list = new ArrayList<>(Arrays.asList(events));
        injectList(list);
    }

    /**
     * Verify that {@code getLastEvent()} returns {@code null} when no events have been recorded.
     */
    @Test
    void getLastEvent_returnsNullWhenEmpty() {
        Assertions.assertNull(recorder.getLastEvent(), "Expected null because no SAX events have been recorded yet");
    }

    /**
     * Record a tiny XML document, then check that {@code getLastEvent()}
     * returns the same instance as the last element of {@link SaxEventRecorder#getSaxEventList()}.
     */
    @Test
    void getLastEvent_returnsLastRecordedEvent() throws Exception {
        // a minimal XML that will generate a start‑element, characters and an end‑element event
        String xml = "<root>Hello</root>";
        try (InputStream is = new ByteArrayInputStream(xml.getBytes())) {
            recorder.recordEvents(is);
        }
        List<SaxEvent> events = recorder.getSaxEventList();
        Assertions.assertFalse(events.isEmpty(), "The recorder should have produced at least one event");
        SaxEvent expectedLast = events.get(events.size() - 1);
        SaxEvent actualLast = recorder.getLastEvent();
        Assertions.assertSame(expectedLast, actualLast, "getLastEvent() should return the same instance as the last element of the internal list");
    }

    /**
     * Group: getLastEvent - non‑empty saxEventList
     * Verify that the method returns the last added element.
     */
    @Test
    void getLastEvent_returnsLastWhenListHasMultipleElements() throws Exception {
        SaxEvent e1 = Mockito.mock(SaxEvent.class);
        SaxEvent e2 = Mockito.mock(SaxEvent.class);
        SaxEvent e3 = Mockito.mock(SaxEvent.class);
        populateList(e1, e2, e3);
        assertSame(e3, recorder.getLastEvent(), "Should return the last element (e3) of the internal list");
    }

    /**
     * Group: getLastEvent - single element
     */
    @Test
    void getLastEvent_returnsOnlyElementWhenListSizeOne() throws Exception {
        SaxEvent only = Mockito.mock(SaxEvent.class);
        populateList(only);
        assertSame(only, recorder.getLastEvent(), "With a single element the method must return that element");
    }

    /**
     * Group: getLastEvent - multiple elements order preserved
     */
    @Test
    void getLastEvent_preservesInsertionOrder() throws Exception {
        SaxEvent e1 = Mockito.mock(SaxEvent.class);
        SaxEvent e2 = Mockito.mock(SaxEvent.class);
        SaxEvent e3 = Mockito.mock(SaxEvent.class);
        populateList(e1, e2, e3);
        // sanity check that order is as we inserted
        List<SaxEvent> internal = recorder.getSaxEventList();
        assertEquals(List.of(e1, e2, e3), internal, "Internal list should keep insertion order");
        assertSame(e3, recorder.getLastEvent(), "The last inserted element (e3) must be returned");
    }

    /**
     * Group: getLastEvent - after clearing list
     */
    @Test
    void getLastEvent_returnsNullAfterListCleared() throws Exception {
        SaxEvent e1 = Mockito.mock(SaxEvent.class);
        SaxEvent e2 = Mockito.mock(SaxEvent.class);
        populateList(e1, e2);
        // clear the list via reflection
        injectList(new ArrayList<>());
        assertNull(recorder.getLastEvent(), "After clearing the internal list the method should return null");
    }

    /**
     * Group: getLastEvent - last element is null
     */
    @Test
    void getLastEvent_returnsNullWhenLastElementIsNull() throws Exception {
        SaxEvent e1 = Mockito.mock(SaxEvent.class);
        // intentionally add a null as the last entry
        populateList(e1, null);
        assertNull(recorder.getLastEvent(), "If the last entry in the list is null, getLastEvent() must return null");
    }

    /**
     * Group: getLastEvent - does not modify list size
     */
    @Test
    void getLastEvent_doesNotChangeListSize() throws Exception {
        SaxEvent e1 = Mockito.mock(SaxEvent.class);
        SaxEvent e2 = Mockito.mock(SaxEvent.class);
        SaxEvent e3 = Mockito.mock(SaxEvent.class);
        SaxEvent e4 = Mockito.mock(SaxEvent.class);
        populateList(e1, e2, e3, e4);
        int sizeBefore = recorder.getSaxEventList().size();
        // invoke accessor
        recorder.getLastEvent();
        int sizeAfter = recorder.getSaxEventList().size();
        assertEquals(sizeBefore, sizeAfter, "Calling getLastEvent() must not alter the size of the internal list");
    }

    /**
     * Group: getLastEvent - NullPointerException when internal list is null
     */
    @Test
    void getLastEvent_throwsNPEWhenInternalListIsNull() throws Exception {
        // force the private field to null
        injectList(null);
        assertThrows(NullPointerException.class, () -> recorder.getLastEvent(), "When saxEventList is null, getLastEvent() should throw NPE");
    }

    /**
     * Group: getLastEvent - IndexOutOfBoundsException from malformed list implementation
     */
    @Test
    void getLastEvent_propagatesIndexOutOfBoundsFromCustomList() throws Exception {
        List<SaxEvent> badList = new AbstractList<>() {

            @Override
            public SaxEvent get(int index) {
                throw new IndexOutOfBoundsException("forced");
            }

            @Override
            public int size() {
                // size says there is an element
                return 1;
            }
        };
        injectList(badList);
        assertThrows(IndexOutOfBoundsException.class, () -> recorder.getLastEvent(), "The custom list throws IOBE; getLastEvent() should let it propagate");
    }

    /**
     * Group: getLastEvent - RuntimeException propagated from list.get
     */
    @Test
    void getLastEvent_propagatesRuntimeExceptionFromCustomList() throws Exception {
        List<SaxEvent> badList = new AbstractList<>() {

            @Override
            public SaxEvent get(int index) {
                throw new RuntimeException("forced");
            }

            @Override
            public int size() {
                return 1;
            }
        };
        injectList(badList);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> recorder.getLastEvent(), "A RuntimeException from the list should be observed by the caller");
        assertEquals("forced", ex.getMessage());
    }
}