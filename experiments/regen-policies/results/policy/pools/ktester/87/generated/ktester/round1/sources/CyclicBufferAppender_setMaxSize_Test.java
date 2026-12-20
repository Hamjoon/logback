package ch.qos.logback.core.read;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CyclicBufferAppender_setMaxSize_Test {

    private CyclicBufferAppender<String> appender;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh appender for each test.
        appender = new CyclicBufferAppender<>();
        appender.start();
    }

    @AfterEach
    void teardownAfterEach() {
        // Stop the appender to release any internal resources.
        if (appender != null) {
            appender.stop();
        }
    }

    @Test
    void defaultMaxSizeIs512() {
        // The default maxSize defined in the class is 512.
        assertEquals(512, appender.getMaxSize(), "Default maxSize should be 512");
    }

    @Test
    void setMaxSizeUpdatesInternalState() {
        // Change the max size and verify that the getter reflects the change.
        int newSize = 128;
        appender.setMaxSize(newSize);
        assertEquals(newSize, appender.getMaxSize(), "maxSize should be updated to the value supplied to setMaxSize");
    }

    @Test
    void bufferRespectsNewMaxSizeAfterSetting() {
        // Set a small max size, append more elements than the size,
        // and verify that only the most recent 'maxSize' elements are retained.
        int newMax = 2;
        appender.setMaxSize(newMax);
        // Append three distinct events.
        appender.append("first");
        appender.append("second");
        appender.append("third");
        // Length should never exceed the configured max size.
        assertEquals(newMax, appender.getLength(), "Buffer length should be limited to the configured maxSize");
        // The retained elements should be the most recent ones.
        assertEquals("second", appender.get(0), "The oldest retained element should be the second appended value");
        assertEquals("third", appender.get(1), "The newest retained element should be the third appended value");
    }

    @Test
    void setMaxSizeToZeroResultsInEmptyBuffer() {
        // Setting maxSize to zero should effectively disable storage;
        // the buffer length must stay at 0 regardless of appends.
        appender.setMaxSize(0);
        appender.append("anything");
        assertEquals(0, appender.getLength(), "When maxSize is zero, buffer length should remain zero");
    }

    /**
     * Changing the size after the appender has started must re‑initialise the
     * internal {@link ch.qos.logback.core.helpers.CyclicBuffer} so that
     * excess elements are discarded.
     */
    @Test
    void setMaxSizeAfterStartReinitialisesCyclicBuffer() {
        // Fill the buffer with two events.
        appender.append("a");
        appender.append("b");
        assertEquals(2, appender.getLength(), "Buffer should contain two elements before resizing");
        // Shrink the buffer.
        appender.setMaxSize(1);
        // After resizing, length must not exceed the new maxSize.
        assertTrue(appender.getLength() <= 1, "Buffer length must not exceed new maxSize after resizing");
        // If an element remains, it must be the most recent one.
        if (appender.getLength() == 1) {
            assertEquals("b", appender.get(0), "When shrinking, the most recent event should be retained");
        }
    }
}
