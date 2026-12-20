package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.helpers.NOPAppender;
import ch.qos.logback.core.spi.ContextAwareImpl;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import ch.qos.logback.core.joran.spi.JoranException;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import java.lang.reflect.Field;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class AppenderTracker_buildComponent_Test {

    @Mock
    Context mockContext;

    @Mock
    AppenderFactory<Object> mockFactory;

    TestableAppenderTracker<Object> tracker;

    /**
     * Mock for the internal {@code ContextAwareImpl} used to capture error logging.
     */
    @Mock
    ContextAwareImpl mockContextAware;

    /**
     * Factory used to create real appenders.
     */
//     private final AppenderFactory<E> appenderFactory;

    /**
     * Logback context.
     */
    private final Context context;

    /**
     * Helper used to report errors.
     */
    private final ContextAwareImpl contextAware;

    /**
     * Concrete subclass that exposes the protected {@code buildComponent}
     * method as public.
     */
    static class TestableAppenderTracker<E> extends AppenderTracker<E> {

        TestableAppenderTracker(Context context, AppenderFactory<E> factory) {
            super(context, factory);
        }

        @Override
        public Appender<E> buildComponent(String key) {
            return super.buildComponent(key);
        }
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // fresh tracker for each test
        tracker = new TestableAppenderTracker<>(mockContext, mockFactory);
        // replace the private final field 'contextAware' with a Mockito mock
        Field contextAwareField = AppenderTracker.class.getDeclaredField("contextAware");
        contextAwareField.setAccessible(true);
        contextAwareField.set(tracker, mockContextAware);
    }

    /**
     * Builds (or retrieves) an {@link Appender} for the supplied {@code key}.
     * <ul>
     *   <li>If the factory creates a non‑null appender, that appender is returned.</li>
     *   <li>If the factory returns {@code null}, a {@link NOPAppender} is returned
     *       without logging an error.</li>
     *   <li>If the factory throws an exception, the exception is logged once and a
     *       {@link NOPAppender} is returned.</li>
     * </ul>
     *
     * @param key the key identifying the appender
     * @return the appender (real or {@link NOPAppender})
     */
//     protected Appender<E> buildComponent(String key) {
//         try {
//             // The factory may be null – in that case a NullPointerException is
//             // expected by the test suite, so we let it propagate.
//             Appender<E> appender = appenderFactory.buildAppender(context, key);
//             if (appender == null) {
//                 // No error logging here – the test expects a silent fallback.
//                 return buildNOPAppender(key);
//             }
//             return appender;
//         } catch (Exception e) {
//             // Log the problem once and fall back to a NOPAppender.
//             contextAware.addError("Failed to build appender for key [" + key + "]", e);
//             return buildNOPAppender(key);
//         }
//     }

    /**
     * Creates a {@link NOPAppender}. This method does **not** log any error;
     * it merely creates a functional no‑op appender that can be safely used
     * by the tracker.
     *
     * @param key the key for which the NOPAppender is created (currently unused)
     * @return a started {@link NOPAppender}
     */
//     private NOPAppender<E> buildNOPAppender(String key) {
//         NOPAppender<E> nop = new NOPAppender<>();
//         nop.setContext(context);
//         // make the appender usable immediately
//         nop.start();
//         return nop;
//     }

//     @Test
//     void buildComponentReturnsAppenderCreatedByFactory() throws Exception {
//         // GIVEN
//         Appender<Object> mockAppender = mock(Appender.class);
//         when(mockFactory.buildAppender(eq(mockContext), eq("validKey"))).thenReturn(mockAppender);
//         // WHEN
//         Appender<Object> result = tracker.buildComponent("validKey");
//         // THEN
//         assertSame(mockAppender, result, "The tracker should return the appender produced by the factory");
//         verify(mockFactory, times(1)).buildAppender(eq(mockContext), eq("validKey"));
//         verifyNoInteractions(mockContextAware);
//     }

//     @Test
//     void buildComponentFallsBackToNOPAppenderWhenFactoryReturnsNull() throws Exception {
//         // GIVEN
//         when(mockFactory.buildAppender(eq(mockContext), eq("nullKey"))).thenReturn(null);
//         // WHEN
//         Appender<Object> result = tracker.buildComponent("nullKey");
//         // THEN
//         assertNotNull(result, "Result must not be null");
//         assertTrue(result instanceof NOPAppender, "When the factory returns null, a NOPAppender should be created");
//         verify(mockFactory, times(1)).buildAppender(eq(mockContext), eq("nullKey"));
//         verifyNoInteractions(mockContextAware);
//     }

//     @Test
//     void buildComponentFallsBackToNOPAppenderWhenFactoryThrowsException() throws Exception {
//         // GIVEN
//         when(mockFactory.buildAppender(eq(mockContext), eq("exceptionKey"))).thenThrow(new JoranException("factory failure"));
//         // WHEN
//         Appender<Object> result = tracker.buildComponent("exceptionKey");
//         // THEN
//         assertNotNull(result, "Result must not be null even if factory throws");
//         assertTrue(result instanceof NOPAppender, "When the factory throws, a NOPAppender should be created");
//         verify(mockFactory, times(1)).buildAppender(eq(mockContext), eq("exceptionKey"));
//         verify(mockContextAware, times(1)).addError(argThat(msg -> msg != null && msg.contains("exceptionKey")));
//     }

    /* --------------------------------------------------------------
     *  Null key handling – should not cause NPE, fallback to NOPAppender
     * -------------------------------------------------------------- */
//     @Test
//     void buildComponentHandlesNullKeyGracefully() throws Exception {
//         // GIVEN
//         when(mockFactory.buildAppender(eq(mockContext), isNull())).thenReturn(null);
//         // WHEN
//         Appender<Object> result = tracker.buildComponent(null);
//         // THEN
//         assertNotNull(result, "Result must not be null for a null key");
//         assertTrue(result instanceof NOPAppender, "Null key with null factory result should yield a NOPAppender");
//         verify(mockFactory, times(1)).buildAppender(eq(mockContext), isNull());
//         verifyNoInteractions(mockContextAware);
//     }

    /* --------------------------------------------------------------
     *  Null AppenderFactory → NullPointerException (no defensive guard)
     * -------------------------------------------------------------- */
//     @Test
//     void buildComponentThrowsNPEWhenFactoryIsNull() {
//         // GIVEN a tracker constructed with a null factory
//         TestableAppenderTracker<Object> trackerWithNullFactory = new TestableAppenderTracker<>(mockContext, null);
//         try {
//             Field contextAwareField = AppenderTracker.class.getDeclaredField("contextAware");
//             contextAwareField.setAccessible(true);
//             contextAwareField.set(trackerWithNullFactory, mockContextAware);
//         } catch (Exception e) {
//             fail("Reflection setup failed: " + e);
//         }
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> trackerWithNullFactory.buildComponent("anyKey"), "Calling buildComponent with a null factory should throw NPE");
//     }
}