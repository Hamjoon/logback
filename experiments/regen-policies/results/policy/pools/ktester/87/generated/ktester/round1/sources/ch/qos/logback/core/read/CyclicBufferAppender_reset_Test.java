package ch.qos.logback.core.read;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class CyclicBufferAppender_reset_Test {

    private CyclicBufferAppender<String> appender;

    /**
     * Number of events to insert into the buffer for the “clear” test.
     */
    private static final int NUMBER_OF_EVENTS = 10;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh appender for each test and start it so that it can accept events.
        appender = new CyclicBufferAppender<>();
        appender.start();
    }

    @AfterEach
    void teardownAfterEach() {
        // Stop the appender to release any resources it may hold.
        if (appender != null) {
            appender.stop();
        }
        appender = null;
    }

    @Test
    void resetShouldClearBufferWhenItContainsElements() {
        // given: fill the buffer with the requested number of distinct strings
        for (int i = 0; i < NUMBER_OF_EVENTS; i++) {
            appender.append("event-" + i);
        }
        assertEquals(NUMBER_OF_EVENTS, appender.getLength(), "Pre‑condition: buffer should contain the expected number of elements");
        // when
        appender.reset();
        // then
        assertEquals(0, appender.getLength(), "Buffer should be empty after reset");
    }

    @Test
    void resetShouldBeIdempotentWhenBufferIsAlreadyEmpty() {
        // given: an empty buffer
        assertEquals(0, appender.getLength(), "Pre‑condition: buffer should start empty");
        // when
        appender.reset();
        // then
        assertEquals(0, appender.getLength(), "Buffer should remain empty after reset on an empty buffer");
    }

    @Test
    void resetShouldAllowFurtherAppendingAfterClear() {
        // given
        appender.append("initial");
        assertEquals(1, appender.getLength(), "Pre‑condition: buffer should contain one element before reset");
        // when
        appender.reset();
        assertEquals(0, appender.getLength(), "Buffer should be empty after reset");
        // then: we can append again and the buffer behaves normally
        appender.append("new");
        assertEquals(1, appender.getLength(), "Buffer should contain one element after re‑appending");
        assertEquals("new", appender.get(0), "The element stored after reset should be the newly appended one");
    }

    @Test
    @DisplayName("reset() should throw NullPointerException when internal CyclicBuffer is null")
    void resetShouldThrowNPEWhenInternalBufferIsNull() throws Exception {
        // given: force the internal buffer reference to null via reflection
        Field cbField = CyclicBufferAppender.class.getDeclaredField("cb");
        cbField.setAccessible(true);
        cbField.set(appender, null);
        // when / then: invoking reset() must throw NPE
        assertThrows(NullPointerException.class, () -> appender.reset(), "Calling reset() with a null internal CyclicBuffer should raise NullPointerException");
    }
}
