package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import static org.mockito.Mockito.*;
import java.util.List;
import ch.qos.logback.core.joran.event.SaxEvent;

@ExtendWith(MockitoExtension.class)
class SaxEventInterpretationContext_getSaxEventInterpreter_Test {

    @Mock
    Context mockContext;

    @Mock
    SaxEventInterpreter mockInterpreter;

    SaxEventInterpretationContext interpretationContext;

    // A minimal concrete implementation used for spying.
    private static class DummySaxEventInterpreter extends SaxEventInterpreter {

        DummySaxEventInterpreter() {
            // The superclass constructor requires several arguments; they are not used in the
            // tests, so we pass nulls.
            super(null, null, null, null);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // By default construct with a null interpreter – many tests will set it explicitly.
        interpretationContext = new SaxEventInterpretationContext(mockContext, null);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the reference to help GC; not strictly required
        interpretationContext = null;
    }

    /**
     * Helper to set the private {@code saxEventInterpreter} field via reflection.
     */
    private static void setInterpreter(SaxEventInterpretationContext ctx, SaxEventInterpreter interpreter) throws Exception {
        try {
            Field f = SaxEventInterpretationContext.class.getDeclaredField("saxEventInterpreter");
            f.setAccessible(true);
            f.set(ctx, interpreter);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void getSaxEventInterpreter_shouldReturnInterpreterProvidedInConstructor() {
        // Arrange – recreate the context with a concrete interpreter
        interpretationContext = new SaxEventInterpretationContext(mockContext, mockInterpreter);
        // When
        SaxEventInterpreter returned = interpretationContext.getSaxEventInterpreter();
        // Then
        assertNotNull(returned, "The returned interpreter should not be null");
        assertSame(mockInterpreter, returned, "The getter must return the exact instance supplied to the constructor");
    }

    @Test
    void getSaxEventInterpreter_multipleCallsShouldReturnSameInstance()throws Exception {
        // Arrange – assign a mock interpreter via reflection
        setInterpreter(interpretationContext, mockInterpreter);
        // When
        SaxEventInterpreter firstCall = interpretationContext.getSaxEventInterpreter();
        SaxEventInterpreter secondCall = interpretationContext.getSaxEventInterpreter();
        // Then
        assertSame(firstCall, secondCall, "Subsequent calls must return the identical interpreter instance");
    }

    /* --------------------------------------------------------------
     *  1. Default state – no interpreter assigned
     * -------------------------------------------------------------- */
    @Test
    void getSaxEventInterpreter_whenNeverAssigned_returnsNull() {
        // When
        SaxEventInterpreter result = interpretationContext.getSaxEventInterpreter();
        // Then
        assertNull(result, "A freshly created context without an interpreter must return null");
    }

    /* --------------------------------------------------------------
     *  3. Re‑assignment after construction
     * -------------------------------------------------------------- */
    @Test
    void getSaxEventInterpreter_afterReassignment_returnsLatestInstance() throws Exception {
        // Arrange – first assignment
        SaxEventInterpreter first = mock(SaxEventInterpreter.class);
        setInterpreter(interpretationContext, first);
        // Act – reassign with a different instance
        SaxEventInterpreter second = mock(SaxEventInterpreter.class);
        setInterpreter(interpretationContext, second);
        // Assert
        SaxEventInterpreter result = interpretationContext.getSaxEventInterpreter();
        assertSame(second, result, "Getter must reflect the most recent assignment (second instance)");
    }

    @Test
    void getSaxEventInterpreter_assignNullAfterNonNull_returnsNull() throws Exception {
        // Arrange – assign a non‑null interpreter first
        setInterpreter(interpretationContext, mockInterpreter);
        // Act – assign null
        setInterpreter(interpretationContext, null);
        // Assert
        assertNull(interpretationContext.getSaxEventInterpreter(), "After assigning null the getter must return null");
    }

    @Test
    void getSaxEventInterpreter_withSpy_returnsSpyInstance() throws Exception {
        // Arrange – create a real interpreter and spy on it
        DummySaxEventInterpreter real = new DummySaxEventInterpreter();
        SaxEventInterpreter spy = spy(real);
        setInterpreter(interpretationContext, spy);
        // When
        SaxEventInterpreter result = interpretationContext.getSaxEventInterpreter();
        // Then
        assertSame(spy, result, "The getter must return the exact spy instance (no wrapping or copying)");
    }

    /* --------------------------------------------------------------
     *  5. Concurrent visibility
     * -------------------------------------------------------------- */
    @Test
    void getSaxEventInterpreter_concurrentVisibility_returnsWriterThreadValue() throws Exception {
        // Arrange
        CountDownLatch writerReady = new CountDownLatch(1);
        CountDownLatch readerReady = new CountDownLatch(1);
        SaxEventInterpreter writerInterpreter = mock(SaxEventInterpreter.class);
        Thread writer = new Thread(() -> {
            try {
                setInterpreter(interpretationContext, writerInterpreter);
                // signal that assignment is done
                writerReady.countDown();
                // wait until reader has attempted to read
                readerReady.await();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
        Thread reader = new Thread(() -> {
            try {
                // Ensure writer has performed the assignment
                writerReady.await();
                SaxEventInterpreter read = interpretationContext.getSaxEventInterpreter();
                assertSame(writerInterpreter, read, "Reader thread must see the interpreter set by writer thread");
                // signal completion
                readerReady.countDown();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                fail("Test interrupted", e);
            }
        });
        // Act
        writer.start();
        reader.start();
        // Wait for both threads to finish (with a reasonable timeout)
        writer.join(TimeUnit.SECONDS.toMillis(5));
        reader.join(TimeUnit.SECONDS.toMillis(5));
        // If either thread is still alive, the test has failed
        assertFalse(writer.isAlive(), "Writer thread should have terminated");
        assertFalse(reader.isAlive(), "Reader thread should have terminated");
    }
}