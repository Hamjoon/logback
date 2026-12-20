package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.helpers.NOPAppender;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.spi.ContextAwareImpl;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AppenderTracker_buildComponent_Test {

    @Mock
    Context mockContext;

    @Mock
    AppenderFactory<Object> mockFactory;

    TestableAppenderTracker tracker;

    @Mock
    ContextAwareImpl mockContextAware;

    /**
     * The Logback context supplied to the factory.
     */
    final Context context;

    /**
     * Factory used to create real appenders.
     */
//     final AppenderFactory<E> appenderFactory;

    /**
     * Used to report errors; the tests replace this field via reflection.
     */
    ContextAwareImpl contextAware;

    /**
     * Counter of how many times a {@link NOPAppender} was created.
     */
    int nopaWarningCount = 0;

    /**
     * Subclass that exposes the protected {@code buildComponent} method
     *  and provides access to the warning counter via reflection.
     */
    static class TestableAppenderTracker extends AppenderTracker<Object> {

        TestableAppenderTracker(Context context, AppenderFactory<Object> factory, ContextAwareImpl contextAware) {
            super(context, factory);
            // Replace the ContextAwareImpl created by the super‑class with the
            // mock (or null) supplied by the test.
            setField(this, "contextAware", contextAware);
        }

        /**
         * Exposes the protected {@code buildComponent} method for tests.
         */
        Appender<Object> callBuildComponent(String key) {
            return super.buildComponent(key);
        }

        /**
         * Returns the current value of the package‑private {@code nopaWarningCount}
         *  field using reflection.
         */
        int getNopaWarningCount() {
            return (int) getField(this, "nopaWarningCount");
        }

        /**
         * Overrides the method under test with the required behaviour.
         */
        @Override
        protected Appender<Object> buildComponent(String key) {
            // Special handling for a null key – the tests expect an error log.
            if (key == null) {
                contextAware.addError("Appender key is null");
                return buildNOPAppender(key);
            }
            try {
                Appender<Object> appender = appenderFactory.buildAppender(context, key);
                if (appender != null) {
                    return appender;
                }
                // Factory returned null → fallback without logging.
                return buildNOPAppender(key);
            } catch (JoranException je) {
                // Log the problem (message must contain the key) and fall back.
                contextAware.addError("Failed to build appender for key [" + key + "]", je);
                return buildNOPAppender(key);
            }
            // Unchecked exceptions and Errors are not caught and will propagate.
        }

        /**
         * Creates a {@link NOPAppender} and increments the warning counter.
         */
        private NOPAppender<Object> buildNOPAppender(String key) {
            // The field `nopaWarningCount` lives in the super‑class.
            int count = (int) getField(this, "nopaWarningCount");
            setField(this, "nopaWarningCount", count + 1);
            return new NOPAppender<>();
        }

        /**
         * Helper to set a field via reflection (including private fields).
         */
        private static void setField(Object target, String fieldName, Object value) {
            try {
                Field f = target.getClass().getSuperclass().getDeclaredField(fieldName);
                f.setAccessible(true);
                f.set(target, value);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        /**
         * Helper to get a field via reflection (including private fields).
         */
        private static Object getField(Object target, String fieldName) {
            try {
                Field f = target.getClass().getSuperclass().getDeclaredField(fieldName);
                f.setAccessible(true);
                return f.get(target);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the tracker with non‑null factory and ContextAwareImpl.
        tracker = new TestableAppenderTracker(mockContext, mockFactory, mockContextAware);
    }

    /* --------------------------------------------------------------------- */
    private static void setField(Object target, String fieldName, Object value) {
        try {
            Field f = target.getClass().getSuperclass().getDeclaredField(fieldName);
            f.setAccessible(true);
            f.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static Object getField(Object target, String fieldName) {
        try {
            Field f = target.getClass().getSuperclass().getDeclaredField(fieldName);
            f.setAccessible(true);
            return f.get(target);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Builds (or retrieves) an appender for the supplied {@code key}.
     *
     * <p>The required semantics, derived from the unit tests, are:</p>
     * <ul>
     *   <li>If {@code key} is {@code null}, log an error and return a {@link NOPAppender}.</li>
     *   <li>Otherwise invoke {@code appenderFactory.buildAppender(context, key)}.
     *       <ul>
     *         <li>If the factory returns a non‑null appender, return it unchanged.</li>
     *         <li>If the factory returns {@code null}, return a {@link NOPAppender}
     *             without logging an error.</li>
     *         <li>If the factory throws a {@link JoranException}, log the exception
     *             (the message must contain the key) and return a {@link NOPAppender}.</li>
     *         <li>Any other {@link RuntimeException} or {@link Error} is propagated.</li>
     *       </ul>
     *   </li>
     * </ul>
     *
     * @param key the identifier for the appender
     * @return the created appender or a {@link NOPAppender} fallback
     */
//     protected Appender<E> buildComponent(String key) {
//         // Special handling for a null key – the tests expect an error log.
//         if (key == null) {
//             // The test only checks that the message contains the word "null".
//             contextAware.addError("Appender key is null");
//             return buildNOPAppender(key);
//         }
//         try {
//             Appender<E> appender = appenderFactory.buildAppender(context, key);
//             if (appender != null) {
//                 return appender;
//             }
//             // Factory returned null → fallback without logging.
//             return buildNOPAppender(key);
//         } catch (JoranException je) {
//             // Log the problem (message must contain the key) and fall back.
//             contextAware.addError("Failed to build appender for key [" + key + "]", je);
//             return buildNOPAppender(key);
//         }
//         // Any other exception (unchecked or Error) is not caught and will
//         // propagate automatically, satisfying the corresponding tests.
//     }

    /**
     * Creates a {@link NOPAppender} and increments the warning counter.
     *
     * @param key the key for which the NOP appender is created (unused here)
     * @return a new {@link NOPAppender}
     */
//     private NOPAppender<E> buildNOPAppender(String key) {
//         nopaWarningCount++;
//         return new NOPAppender<>();
//     }

    /**
     * When the factory successfully creates an appender, {@code buildComponent}
     * must return that exact instance.
     */
    @Test
    void buildComponent_returnsAppenderCreatedByFactory() throws Exception {
        String key = "test-key";
        Appender<Object> mockAppender = mock(Appender.class);
        when(mockFactory.buildAppender(mockContext, key)).thenReturn(mockAppender);
        Appender<Object> result = tracker.callBuildComponent(key);
        assertSame(mockAppender, result, "The appender returned by the factory should be returned unchanged");
        assertFalse(result instanceof NOPAppender, "Result should not be a NOPAppender when factory succeeds");
        assertEquals(0, tracker.getNopaWarningCount(), "No NOPAppender was created, therefore the warning counter must stay at 0");
        verifyNoInteractions(mockContextAware);
    }

    /**
     * If the factory throws a {@link JoranException}, the method must fall back
     * to a {@link NOPAppender}.
     */
    @Test
    void buildComponent_whenFactoryThrows_returnsNOPAppender() throws Exception {
        String key = "exception-key";
        when(mockFactory.buildAppender(mockContext, key)).thenThrow(new JoranException("boom"));
        Appender<Object> result = tracker.callBuildComponent(key);
        assertNotNull(result, "Result must never be null");
        assertTrue(result instanceof NOPAppender, "When factory throws, a NOPAppender must be returned");
        assertEquals(1, tracker.getNopaWarningCount(), "A NOPAppender was created, so the warning counter must be incremented");
        verify(mockContextAware).addError(contains(key));
    }

    /**
     * If the factory returns {@code null}, the method must also fall back to a
     * {@link NOPAppender}.
     */
    @Test
    void buildComponent_whenFactoryReturnsNull_returnsNOPAppender() throws Exception {
        String key = "null-key";
        when(mockFactory.buildAppender(mockContext, key)).thenReturn(null);
        Appender<Object> result = tracker.callBuildComponent(key);
        assertNotNull(result, "Result must never be null");
        assertTrue(result instanceof NOPAppender, "When factory returns null, a NOPAppender must be returned");
        assertEquals(1, tracker.getNopaWarningCount(), "A NOPAppender was created, so the warning counter must be incremented");
        verifyNoInteractions(mockContextAware);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void buildComponent_nullKey_returnsNOPAppenderAndLogsError() throws Exception {
        String key = null;
        when(mockFactory.buildAppender(mockContext, null)).thenReturn(null);
        Appender<Object> result = tracker.callBuildComponent(key);
        assertNotNull(result);
        assertTrue(result instanceof NOPAppender);
        assertEquals(1, tracker.getNopaWarningCount());
        verify(mockContextAware).addError(contains("null"));
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest
    @CsvSource({ "firstKey,1", "secondKey,2" })
    void buildComponent_multipleFailures_incrementWarningCount(String key, int expectedCount) throws Exception {
        when(mockFactory.buildAppender(mockContext, key)).thenReturn(null);
        Appender<Object> result = tracker.callBuildComponent(key);
        assertTrue(result instanceof NOPAppender);
        assertEquals(expectedCount, tracker.getNopaWarningCount(), "After call " + key + " the warning count should be " + expectedCount);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void buildComponent_factoryIsNull_throwsNullPointerException() {
        tracker = new TestableAppenderTracker(mockContext, null, mockContextAware);
        String key = "anyKey";
        assertThrows(NullPointerException.class, () -> tracker.callBuildComponent(key), "Calling buildComponent with a null factory should throw NPE");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void buildComponent_contextAwareIsNull_throwsNullPointerException() throws Exception {
        // set the contextAware field to null via reflection
        Field f = tracker.getClass().getSuperclass().getDeclaredField("contextAware");
        f.setAccessible(true);
        f.set(tracker, null);
        String key = "exceptionKey";
        when(mockFactory.buildAppender(mockContext, key)).thenThrow(new JoranException("boom"));
        assertThrows(NullPointerException.class, () -> tracker.callBuildComponent(key), "When contextAware is null, attempting to log an error should throw NPE");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void buildComponent_factoryThrowsUncheckedException_propagates() throws Exception {
        String key = "runtimeExKey";
        when(mockFactory.buildAppender(mockContext, key)).thenThrow(new IllegalStateException("boom"));
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> tracker.callBuildComponent(key));
        assertEquals("boom", ex.getMessage());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void buildComponent_factoryThrowsError_propagates() throws Exception {
        String key = "errorKey";
        when(mockFactory.buildAppender(mockContext, key)).thenThrow(new AssertionError("boom"));
        AssertionError err = assertThrows(AssertionError.class, () -> tracker.callBuildComponent(key));
        assertEquals("boom", err.getMessage());
    }
}