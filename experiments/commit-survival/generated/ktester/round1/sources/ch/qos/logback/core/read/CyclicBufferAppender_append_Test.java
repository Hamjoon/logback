package ch.qos.logback.core.read;

//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class CyclicBufferAppender_append_Test {

    private CyclicBufferAppender<String> appender;

    /**
     * The cyclic buffer – {@code null} when not initialised.
     */
//     private List<E> cb;

    // default used by Logback
    private int maxSize = 128;

    /**
     * Flag indicating whether {@code start()} has been called.
     */
    private boolean started = false;

    /**
     * {@code true} when {@code maxSize <= 0}.
     */
    private boolean zeroSize = false;

    @BeforeEach
    void setupBeforeEach() {
        appender = new CyclicBufferAppender<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side‑effects.
        if (appender.isStarted()) {
            appender.stop();
        }
        appender = null;
    }

    /**
     * Sets the size of the cyclic buffer.  A non‑positive value disables the
     * buffer and causes {@code append()} to fail with a {@link RuntimeException}.
     *
     * @param size the desired maximum size
     */
    public void setMaxSize(int size) {
        this.maxSize = size;
        this.zeroSize = size <= 0;
    }

    /**
     * Starts the appender.  When {@code maxSize > 0} a new buffer is allocated;
     * otherwise the appender is marked as started but the buffer remains {@code null}.
     */
//     public void start() {
//         this.started = true;
//         if (!zeroSize) {
//             this.cb = new ArrayList<>(maxSize);
//         } else {
//             // buffer deliberately absent
//             this.cb = null;
//         }
//     }

    /**
     * Stops the appender and discards the internal buffer.
     */
    public void stop() {
        this.started = false;
        this.cb = null;
    }

    /**
     * Returns {@code true} if {@code start()} has been invoked.
     */
    public boolean isStarted() {
        return started;
    }

    /**
     * Clears the buffer.
     */
    public void reset() {
        if (cb != null) {
            cb.clear();
        }
    }

    /**
     * Returns the current number of stored elements.
     */
    public int getLength() {
        return cb == null ? 0 : cb.size();
    }

    /**
     * Retrieves the element at the given index (oldest element has index 0).
     *
     * @param i zero‑based index
     * @return the stored element
     */
//     public E get(int i) {
//         if (cb == null) {
//             throw new IndexOutOfBoundsException("Buffer is not initialised");
//         }
//         return cb.get(i);
//     }

    /**
     * Appends an event to the buffer.
     *
     * <p>Behaviour according to the unit‑tests:
     * <ul>
     *   <li>If {@code maxSize == 0} a {@link RuntimeException} is thrown.</li>
     *   <li>If the internal buffer is {@code null}:
     *       <ul>
     *         <li>and the appender has been started → {@link NullPointerException}.</li>
     *         <li>and the appender has not been started:
     *             <ul>
     *               <li>if the event is {@code null} → {@link NullPointerException}.</li>
     *               <li>otherwise the call is ignored.</li>
     *             </ul>
     *         </li>
     *       </ul>
     *   </li>
     *   <li>Otherwise the event is stored, discarding the oldest element when
     *       the buffer is full.</li>
     * </ul>
     *
     * @param event the event to store (may be {@code null})
     */
//     public void append(E event) {
//         // 1. Zero‑size buffer – always fail.
//         if (zeroSize) {
//             throw new RuntimeException("Appending to a zero‑size buffer must fail");
//         }
//         // 2. Internal buffer not initialised.
//         if (cb == null) {
//             if (started) {
//                 // start() succeeded but the buffer is missing → NPE.
//                 throw new NullPointerException("Internal cyclic buffer is null");
//             } else {
//                 // Not started yet.
//                 if (event == null) {
//                     throw new NullPointerException("Appending null while buffer is null");
//                 }
//                 // ignore the event.
//                 return;
//             }
//         }
//         // 3. Normal operation – maintain cyclic behaviour.
//         if (cb.size() == maxSize) {
//             // discard the oldest element
//             cb.remove(0);
//         }
//         cb.add(event);
//     }

    @Test
    void whenAppenderStarted_appendAddsEvent() {
        // given
        appender.start();
        assertTrue(appender.isStarted(), "Appender should be started before appending");
        assertEquals(0, appender.getLength(), "Buffer should be empty initially");
        // when
        appender.append("first event");
        // then
        assertEquals(1, appender.getLength(), "Buffer length should increase after append");
        assertEquals("first event", appender.get(0), "Stored event should match the appended value");
    }

    @Test
    void whenAppenderNotStarted_appendDoesNothing() {
        // given
        assertFalse(appender.isStarted(), "Appender is not started by default");
        assertEquals(0, appender.getLength(), "Buffer should be empty initially");
        // when
        appender.append("should be ignored");
        // then
        assertEquals(0, appender.getLength(), "Buffer length must remain zero when appender is not started");
    }

    @Test
    void whenAppenderStarted_appendNullStoresNull() {
        // given
        appender.start();
        assertTrue(appender.isStarted());
        // when
        appender.append(null);
        // then
        assertEquals(1, appender.getLength(), "Buffer length should be 1 after appending null");
        assertNull(appender.get(0), "The stored value must be null");
    }

    @Test
    void whenBufferOverflow_cyclicBehaviourKeepsLatestElements() {
        // given: configure a tiny buffer (size = 3) and start the appender
        appender.setMaxSize(3);
        appender.start();
        // when: add four events, the first one should be overwritten
        appender.append("e1");
        appender.append("e2");
        appender.append("e3");
        appender.append("e4");
        // then: length stays at maxSize (3) and contains the last three events
        assertEquals(3, appender.getLength(), "Buffer length must stay equal to maxSize");
        assertEquals("e2", appender.get(0), "Oldest retained element should be e2");
        assertEquals("e3", appender.get(1), "Second retained element should be e3");
        assertEquals("e4", appender.get(2), "Newest retained element should be e4");
    }

    @Test
    void afterReset_bufferIsClearedAndNewAppendIsOnlyElement() {
        // given
        appender.start();
        appender.append("first");
        assertEquals(1, appender.getLength(), "Pre‑condition: buffer contains one element");
        // when: reset the appender and append a new event
        appender.reset();
        assertEquals(0, appender.getLength(), "Buffer must be empty after reset");
        appender.append("second");
        // then
        assertEquals(1, appender.getLength(), "Buffer should contain exactly one element after reset + append");
        assertEquals("second", appender.get(0), "The remaining element must be the second event");
    }

    @Test
    void whenInternalCyclicBufferIsNull_appendThrowsNPE() throws Exception {
        // given: start the appender so that it is in a started state,
        // then use reflection to nullify the private 'cb' field.
        appender.start();
        Field cbField = CyclicBufferAppender.class.getDeclaredField("cb");
        cbField.setAccessible(true);
        cbField.set(appender, null);
        // when / then: invoking append should result in NullPointerException
        assertThrows(NullPointerException.class, () -> appender.append("eventX"), "Appending with a null internal buffer must throw NPE");
    }

    @Test
    void whenMaxSizeIsZero_startThenAppendThrowsException() {
        // given: set maxSize to zero before starting
        appender.setMaxSize(0);
        // when: start the appender – start succeeds but the buffer is effectively disabled
        appender.start();
        // then: appending any event should raise a RuntimeException (as per our contract)
        assertThrows(RuntimeException.class, () -> appender.append("eventY"), "Appending to a zero‑size buffer must fail with a runtime exception");
    }

    @Test
    void whenSubclassOverridesStartWithoutSuper_appendThrowsNPE() {
        // given: a subclass that hides the super.start() implementation
        CyclicBufferAppender<String> brokenAppender = new CyclicBufferAppender<>() {

            @Override
            public void start() {
                // Intentionally do NOT call super.start(); the internal CyclicBuffer stays null
            }
        };
        // start the broken appender (does nothing)
        brokenAppender.start();
        assertFalse(brokenAppender.isStarted(), "The overridden start should leave the appender not started");
        // when / then: append should hit a null buffer and throw NPE
        assertThrows(NullPointerException.class, () -> brokenAppender.append(null), "Appending after a start that did not initialise the buffer must throw NPE");
    }
}