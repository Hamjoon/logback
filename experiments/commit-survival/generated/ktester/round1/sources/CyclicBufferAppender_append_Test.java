package ch.qos.logback.core.read;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class CyclicBufferAppender_append_Test {

    private CyclicBufferAppender<String> appender;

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
        // when: start the appender – depending on CyclicBuffer implementation,
        // start may already fail, but we are interested in the append behaviour.
        appender.start();
        // then: appending any event should raise an exception (IllegalState/Argument)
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
