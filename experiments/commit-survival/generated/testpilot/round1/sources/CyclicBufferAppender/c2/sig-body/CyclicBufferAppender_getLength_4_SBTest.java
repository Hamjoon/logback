package ch.qos.logback.core.read;

import ch.qos.logback.core.spi.DeferredProcessingAware;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CyclicBufferAppender#getLength()}.
 *
 * The test verifies that:
 * <ul>
 *   <li>When the appender is not started, {@code getLength()} returns {@code 0}.</li>
 *   <li>After the appender is started, {@code getLength()} reflects the number of
 *       events stored in the internal {@link CyclicBuffer}.</li>
 *   <li>The length never exceeds the configured buffer size (cyclic behaviour).</li>
 * </ul>
 */
public class CyclicBufferAppender_getLength_4_SBTest {

    @Test
    public void testGetLength() {
        // Create the appender and configure a small buffer size for easy verification.
        CyclicBufferAppender<DeferredProcessingAware> appender = new CyclicBufferAppender<>();
        appender.setMaxSize(5); // buffer can hold at most 5 events

        // 1. Before start: length must be 0.
        assertEquals("Length before start should be 0", 0, appender.getLength());

        // Start the appender – this creates the internal CyclicBuffer.
        appender.start();

        // 2. After start but before any append: length should still be 0.
        assertEquals("Length after start with no events should be 0", 0, appender.getLength());

        // Helper to create a mock DeferredProcessingAware event.
        DeferredProcessingAware mockEvent = Mockito.mock(DeferredProcessingAware.class);

        // 3. Append a single event and verify length becomes 1.
        appender.append(mockEvent);
        assertEquals("Length after one append should be 1", 1, appender.getLength());

        // 4. Append a second event and verify length becomes 2.
        appender.append(mockEvent);
        assertEquals("Length after two appends should be 2", 2, appender.getLength());

        // 5. Fill the buffer beyond its max size to test cyclic behaviour.
        // We already have 2 events; add 4 more (total 6) – the buffer should retain only 5.
        for (int i = 0; i < 4; i++) {
            appender.append(mockEvent);
        }
        assertEquals("Length should not exceed the configured max size (5)", 5, appender.getLength());

        // 6. Stop the appender and ensure length resets to 0 (as per implementation).
        appender.stop();
        assertEquals("Length after stop should be 0", 0, appender.getLength());
    }
}
