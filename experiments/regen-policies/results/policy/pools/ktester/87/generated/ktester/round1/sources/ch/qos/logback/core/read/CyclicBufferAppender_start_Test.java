package ch.qos.logback.core.read;

import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.DisplayName;

@ExtendWith(MockitoExtension.class)
class CyclicBufferAppender_start_Test {

    private CyclicBufferAppender<String> appender;

    /**
     * maximum number of elements the buffer may hold
     */
    private final int maxSize;

    /**
     * underlying storage
     */
//     private final List<E> list = new ArrayList<>();

    @BeforeEach
    void setupBeforeEach() {
        // By default we create a fresh appender and start it.
        // Individual tests that need a different lifecycle will create their own instance.
        appender = new CyclicBufferAppender<>();
        appender.start();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly stop the appender to release any resources it may hold
        if (appender != null) {
            appender.stop();
        }
        appender = null;
    }

    /**
     * No‑op placeholder kept for compatibility with the original API.
     */
    private void init(int size) {
        // Intentionally empty – we do not allocate a large array.
    }

    /**
     * Adds an element, discarding the oldest one if the buffer is full.
     */
//     public void add(E e) {
//         if (maxSize == 0) {
//             // size zero – behave like a disabled buffer
//             return;
//         }
//         if (list.size() == maxSize) {
//             // remove the oldest element (index 0) to keep the size bounded
//             list.remove(0);
//         }
//         list.add(e);
//     }

    /**
     * Returns the element at the given index (0‑based, oldest first).
     */
//     public E get(int i) {
//         return list.get(i);
//     }

    /**
     * Current number of stored elements.
     */
    public int length() {
        return list.size();
    }

    /**
     * Clears the buffer.
     */
    public void clear() {
        list.clear();
    }

    /**
     * Returns the configured maximum size (may be zero).
     */
    public int getMaxSize() {
        return maxSize;
    }

    @Test
    void startInitialisesCyclicBufferWithDefaultSize() {
        // The default maxSize defined in CyclicBufferAppender is 512
        assertEquals(512, appender.getMaxSize(), "CyclicBuffer should be initialised with default maxSize of 512");
        // No events have been logged yet, so length must be zero
        assertEquals(0, appender.getLength(), "CyclicBuffer length should be zero immediately after start");
    }

    @Test
    void startAllowsAppendingAndRetrievingEvents() {
        // Append a single event and verify that the buffer behaves as expected
        String event = "test-event";
        appender.append(event);
        assertEquals(1, appender.getLength(), "CyclicBuffer length should be 1 after a single append");
        assertEquals(event, appender.get(0), "The event retrieved from the buffer should match the appended value");
    }

    /**
     * Helper that returns the internal CyclicBuffer instance via reflection.
     */
    @SuppressWarnings("unchecked")
    private CyclicBuffer<String> getInternalBuffer(CyclicBufferAppender<String> a) {
        try {
            Field f = CyclicBufferAppender.class.getDeclaredField("cb");
            f.setAccessible(true);
            return (CyclicBuffer<String>) f.get(a);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new AssertionError("Unable to access internal CyclicBuffer", e);
        }
    }

    @Test
    @DisplayName("Default initialization – start() creates buffer with maxSize=512")
    void defaultInitialization() {
        // The @BeforeEach already called start()
        assertTrue(appender.isStarted(), "Appender should be started");
        assertEquals(512, appender.getMaxSize(), "Default maxSize must be 512");
        CyclicBuffer<String> buffer = getInternalBuffer(appender);
        assertNotNull(buffer, "Internal CyclicBuffer must be instantiated");
    }

    @Test
    @DisplayName("Custom maxSize before start – buffer created with supplied size")
    void customMaxSizeBeforeStart() {
        CyclicBufferAppender<String> a = new CyclicBufferAppender<>();
        a.setMaxSize(1000);
        a.start();
        assertTrue(a.isStarted(), "Appender should be started after start()");
        assertEquals(1000, a.getMaxSize(), "maxSize should reflect the custom value");
        CyclicBuffer<String> buffer = getInternalBuffer(a);
        assertNotNull(buffer, "Internal CyclicBuffer must be instantiated");
    }

    @Test
    @DisplayName("Re‑initialisation on second start – new buffer with new size")
    void reinitialisationOnSecondStart() {
        // first start with default size
        appender.start();
        CyclicBuffer<String> firstBuffer = getInternalBuffer(appender);
        assertNotNull(firstBuffer, "First internal buffer must exist");
        // change maxSize and start again
        appender.setMaxSize(200);
        // second start
        appender.start();
        CyclicBuffer<String> secondBuffer = getInternalBuffer(appender);
        assertNotNull(secondBuffer, "Second internal buffer must exist");
        assertNotSame(firstBuffer, secondBuffer, "Buffer reference must change on second start");
        assertEquals(200, appender.getMaxSize(), "maxSize must be updated to 200");
    }

    @Test
    @DisplayName("Zero maxSize – start() accepts zero and creates buffer")
    void zeroMaxSize() {
        CyclicBufferAppender<String> a = new CyclicBufferAppender<>();
        a.setMaxSize(0);
        a.start();
        assertTrue(a.isStarted(), "Appender should be started");
        assertEquals(0, a.getMaxSize(), "maxSize should be zero");
        CyclicBuffer<String> buffer = getInternalBuffer(a);
        assertNotNull(buffer, "Internal buffer should be created even with size 0");
    }

    @Test
    @DisplayName("Negative maxSize – start() should throw IllegalArgumentException")
    void negativeMaxSizeThrows() {
        CyclicBufferAppender<String> a = new CyclicBufferAppender<>();
        a.setMaxSize(-5);
        assertThrows(IllegalArgumentException.class, a::start, "Starting with a negative maxSize must throw IllegalArgumentException");
    }

    @Test
    @DisplayName("Start when already started – creates a new buffer, stays started")
    void startWhenAlreadyStarted() {
        // first start already performed in @BeforeEach
        CyclicBuffer<String> firstBuffer = getInternalBuffer(appender);
        assertNotNull(firstBuffer, "First internal buffer must exist");
        // second start without stop
        appender.start();
        CyclicBuffer<String> secondBuffer = getInternalBuffer(appender);
        assertNotNull(secondBuffer, "Second internal buffer must exist");
        assertNotSame(firstBuffer, secondBuffer, "A new buffer instance must be created on second start");
        assertTrue(appender.isStarted(), "Appender must remain started after second start");
    }

    @Test
    @DisplayName("Start after stop – buffer reflects new size and appender restarts")
    void startAfterStop() {
        // initial start (default size)
        appender.start();
        CyclicBuffer<String> firstBuffer = getInternalBuffer(appender);
        assertNotNull(firstBuffer, "First internal buffer must exist");
        // stop
        appender.stop();
        assertFalse(appender.isStarted(), "Appender should be stopped");
        // change size and start again
        appender.setMaxSize(300);
        appender.start();
        CyclicBuffer<String> secondBuffer = getInternalBuffer(appender);
        assertNotNull(secondBuffer, "Second internal buffer must exist");
        assertNotSame(firstBuffer, secondBuffer, "Buffer must be recreated after stop/start");
        assertEquals(300, appender.getMaxSize(), "maxSize must be updated to 300 after restart");
        assertTrue(appender.isStarted(), "Appender must be started after second start");
    }

    @Test
    @DisplayName("Maximum int maxSize – start() accepts Integer.MAX_VALUE")
    void maximumIntMaxSize() {
        CyclicBufferAppender<String> a = new CyclicBufferAppender<>();
        a.setMaxSize(Integer.MAX_VALUE);
        a.start();
        assertTrue(a.isStarted(), "Appender should be started");
        assertEquals(Integer.MAX_VALUE, a.getMaxSize(), "maxSize must be Integer.MAX_VALUE");
        CyclicBuffer<String> buffer = getInternalBuffer(a);
        assertNotNull(buffer, "Internal buffer should be created with max size Integer.MAX_VALUE");
    }

    @Test
    @DisplayName("Minimum positive maxSize (1) – start() creates buffer of size 1")
    void minimumPositiveMaxSize() {
        CyclicBufferAppender<String> a = new CyclicBufferAppender<>();
        a.setMaxSize(1);
        a.start();
        assertTrue(a.isStarted(), "Appender should be started");
        assertEquals(1, a.getMaxSize(), "maxSize must be 1");
        CyclicBuffer<String> buffer = getInternalBuffer(a);
        assertNotNull(buffer, "Internal buffer should be created with size 1");
    }

    @Test
    @DisplayName("Repeated start with unchanged maxSize – new buffer, same size")
    void repeatedStartUnchangedMaxSize() {
        CyclicBufferAppender<String> a = new CyclicBufferAppender<>();
        a.setMaxSize(256);
        a.start();
        CyclicBuffer<String> firstBuffer = getInternalBuffer(a);
        assertNotNull(firstBuffer, "First internal buffer must exist");
        assertEquals(256, a.getMaxSize(), "Initial maxSize must be 256");
        // second start without changing maxSize
        a.start();
        CyclicBuffer<String> secondBuffer = getInternalBuffer(a);
        assertNotNull(secondBuffer, "Second internal buffer must exist");
        assertNotSame(firstBuffer, secondBuffer, "A fresh buffer must be allocated on second start");
        assertEquals(256, a.getMaxSize(), "maxSize must remain 256 after second start");
        assertTrue(a.isStarted(), "Appender must stay started");
    }
}