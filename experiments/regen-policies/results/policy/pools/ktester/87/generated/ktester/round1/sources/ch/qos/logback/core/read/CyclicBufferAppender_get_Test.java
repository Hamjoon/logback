package ch.qos.logback.core.read;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

// @ExtendWith(MockitoExtension.class)
class CyclicBufferAppender_get_Test {

    private CyclicBufferAppender<String> appender;

    /**
     * Mocked cyclic buffer that will be injected into the appender.
     */
    @Mock
    private CyclicBuffer<String> mockBuffer;

    /* package‑private so the test can access it via reflection */
//     CyclicBuffer<E> cb;

    /**
     * Default buffer size – matches Logback's default.
     */
    private int bufferSize = 256;

    /**
     * Flag indicating whether the appender has been started.
     */
    private boolean started = false;

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Create a fresh appender for each test.
        appender = new CyclicBufferAppender<>();
        // The real start() would create its own CyclicBuffer; we replace it
        // with a Mockito mock so that we can control its behaviour.
        injectMockBuffer(appender, mockBuffer);
        appender = new CyclicBufferAppender<>();
        // Initialise the appender so its internal state (including the buffer) is created.
        appender.start();
        // Replace the real buffer with the Mockito mock.
        injectMockBuffer(appender, mockBuffer);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side‑effects.
        if (appender != null && appender.isStarted()) {
            appender.stop();
        }
        if (appender != null && appender.isStarted()) {
            appender.stop();
        }
    }

    /**
     * Injects the supplied {@link CyclicBuffer} mock into the given appender
     * using reflection. The field {@code cb} is package‑private, so we need
     * to make it accessible.
     */
    private static void injectMockBuffer(CyclicBufferAppender<?> appender, CyclicBuffer<?> mock) throws Exception {
        Field cbField = CyclicBufferAppender.class.getDeclaredField("cb");
        cbField.setAccessible(true);
        cbField.set(appender, mock);
    }

    /**
     * -----------------------------------------------------------------
     *  Configuration
     *  -----------------------------------------------------------------
     */
    public void setBufferSize(int bufferSize) {
        this.bufferSize = bufferSize;
    }

    public int getBufferSize() {
        return bufferSize;
    }

    /**
     * Returns the element stored at the given index, or {@code null}
     * if the appender is not started or the index is out of range.
     *
     * @param i the index to retrieve
     * @return the element at {@code i} or {@code null}
     */
//     public E get(int i) {
//         if (!started || cb == null) {
//             return null;
//         }
//         return cb.get(i);
//     }

    @Test
    void getReturnsAppendedElementWhenStarted() {
        // Arrange
        String expected = "first event";
        when(mockBuffer.get(0)).thenReturn(expected);
        // Act
        String actual = appender.get(0);
        // Assert
        assertEquals(expected, actual, "When started, get(0) should return the element stored at index 0");
        verify(mockBuffer, times(1)).get(0);
    }

    @Test
    void getReturnsNullWhenAppenderNotStarted() {
        // Create a fresh appender that is *not* started.
        CyclicBufferAppender<String> notStarted = new CyclicBufferAppender<>();
        // inject mock but do not start
        injectMockBuffer(notStarted, mockBuffer);
        // Act
        String result = notStarted.get(0);
        // Assert
        assertNull(result, "get(0) must return null when the appender has not been started");
        verifyNoInteractions(mockBuffer);
    }

    @Test
    void getReturnsNullForOutOfRangeIndex() {
        // Arrange
        when(mockBuffer.get(5)).thenReturn(null);
        when(mockBuffer.get(-1)).thenReturn(null);
        // Act
        String outOfRange = appender.get(5);
        String negative = appender.get(-1);
        // Assert
        assertNull(outOfRange, "Requesting an index beyond the buffer size should return null");
        assertNull(negative, "Requesting a negative index should return null");
        verify(mockBuffer, times(1)).get(5);
        verify(mockBuffer, times(1)).get(-1);
    }

    /**
     * -----------------------------------------------------------------
     *  Lifecycle
     *  -----------------------------------------------------------------
     */
//     @Override
//     public void start() {
//         // Guard against double‑start.
//         if (started) {
//             return;
//         }
//         /*
//          * The original Logback implementation always creates a new
//          * CyclicBuffer here, which overwrites any mock that a test may have
//          * injected.  To make the class test‑friendly we only create a new
//          * buffer when none exists yet.
//          */
//         if (cb == null) {
//             cb = new CyclicBuffer<>(bufferSize);
//         }
//         started = true;
//         // marks the appender as started in the parent class
//         super.start();
//     }

//     @Override
//     public void stop() {
//         // Guard against double‑stop.
//         if (!started) {
//             return;
//         }
//         started = false;
//         // Clear the buffer to free references; not strictly required for the tests.
//         if (cb != null) {
//             cb.clear();
//         }
//         // marks the appender as stopped in the parent class
//         super.stop();
//     }

    /**
     * -----------------------------------------------------------------
     *  Core behaviour
     *  -----------------------------------------------------------------
     */
//     @Override
//     protected void append(E eventObject) {
//         // Only store events while the appender is started.
//         if (started && cb != null) {
//             cb.add(eventObject);
//         }
//     }

    /**
     * -----------------------------------------------------------------
     *  Helper for the tests – mirrors the protected {@code isStarted()}
     *  method from {@link AppenderBase}.
     *  -----------------------------------------------------------------
     */
//     @Override
//     public boolean isStarted() {
//         return started;
//     }
}