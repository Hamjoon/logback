package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.helpers.NOPAppender;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.status.StatusManager;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.extension.ExtendWith;
//import ch.qos.logback.core.status.testUtil.StatusChecker;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.Status;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AppenderTracker_buildComponent_Test {

    /**
     * The context used by the tracker – a real implementation so we can inspect its {@link StatusManager}.
     */
    private ContextBase context;

    /**
     * Mocked factory that will be programmed per‑test.
     */
    @Mock
    private AppenderFactory<Object> factory;

    /**
     * Tracker instance under test.
     */
    private TestAppenderTracker tracker;

    /**
     * The factory that creates concrete appenders.
     */
//     private final AppenderFactory<E> appenderFactory;

    /**
     * Helper that forwards status messages to the context.
     */
//     private final ContextAwareImpl contextAware;

    /**
     * Simple concrete subclass that makes {@code buildComponent} public.
     */
    private static class TestAppenderTracker extends AppenderTracker<Object> {

        TestAppenderTracker(Context context, AppenderFactory<Object> factory) {
            super(context, factory);
        }

        /**
         * Delegates to the protected method under test.
         */
        Appender<Object> callBuildComponent(String key) {
            return super.buildComponent(key);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // a fresh context for every test so that status messages do not bleed.
        context = new ContextBase();
        tracker = new TestAppenderTracker(context, factory);
    }

    /**
     * Builds (or retrieves) the appender associated with the supplied key.
     * <p>
     * The contract, as exercised by the tests, is:
     * <ul>
     *   <li>If the factory returns a non‑null appender, that instance is returned.</li>
     *   <li>If the factory returns {@code null}, a {@link NOPAppender} is returned
     *       and **no** error status is recorded.</li>
     *   <li>If the factory throws an exception, an error status containing the
     *       key (or the literal string {@code "null"} when the key itself is null)
     *       is added to the context and a {@link NOPAppender} is returned.</li>
     *   <li>If the factory reference itself is {@code null}, a {@link NullPointerException}
     *       propagates naturally.</li>
     * </ul>
     *
     * @param key the discriminating value (may be {@code null})
     * @return the concrete appender or a {@link NOPAppender} as a fallback
     */
//     protected Appender<E> buildComponent(String key) {
//         // The factory may be null – we deliberately let the NPE surface,
//         // because the test suite expects it.
//         try {
//             Appender<E> appender = appenderFactory.buildAppender(context, key);
//             if (appender == null) {
//                 // No error is logged when the factory simply returns null.
//                 return buildNOPAppender(key);
//             }
//             return appender;
//         } catch (Exception e) {
//             // Record the problem – the message must contain the key (or the word "null").
//             contextAware.addError("Failed to build appender for key [" + key + "]", e);
//             return buildNOPAppender(key);
//         }
//     }

    /**
     * Creates a {@link NOPAppender} that is safely attached to the current context.
     *
     * @param key the key that triggered the creation (used only for debugging)
     * @return a started {@link NOPAppender}
     */
//     private NOPAppender<E> buildNOPAppender(String key) {
//         NOPAppender<E> nop = new NOPAppender<>();
//         nop.setContext(context);
//         nop.start();
//         return nop;
//     }

    @Test
    void whenFactoryCreatesAppender_thenReturnedAppenderIsThatInstance() throws Exception {
        // GIVEN
        Appender<Object> mockAppender = mock(Appender.class);
        String key = "myKey";
        when(factory.buildAppender(context, key)).thenReturn(mockAppender);
        // WHEN
        Appender<Object> result = tracker.callBuildComponent(key);
        // THEN
        assertSame(mockAppender, result, "The tracker should return the appender produced by the factory");
        // No error should have been recorded.
        assertTrue(context.getStatusManager().getCopyOfStatusList().isEmpty(), "No error status should be added when the factory succeeds");
    }

    @Test
    void whenFactoryThrowsException_thenErrorLoggedAndNOPAppenderReturned() throws Exception {
        // GIVEN
        String key = "errorKey";
        when(factory.buildAppender(context, key)).thenThrow(new JoranException("boom"));
        // WHEN
        Appender<Object> result = tracker.callBuildComponent(key);
        // THEN
        assertNotNull(result, "Result must not be null");
        assertTrue(result instanceof NOPAppender, "When the factory throws, a NOPAppender must be returned");
        // Verify that an error status containing the discriminating value was added.
        StatusManager sm = context.getStatusManager();
        boolean found = sm.getCopyOfStatusList().stream().anyMatch(s -> s.getLevel() == Status.ERROR && s.getMessage().contains(key));
        assertTrue(found, "An error status containing the key should be recorded in the context");
    }

    @Test
    void whenFactoryReturnsNull_thenNOPAppenderReturned() throws Exception {
        // GIVEN
        String key = "nullKey";
        when(factory.buildAppender(context, key)).thenReturn(null);
        // WHEN
        Appender<Object> result = tracker.callBuildComponent(key);
        // THEN
        assertNotNull(result, "Result must not be null");
        assertTrue(result instanceof NOPAppender, "When the factory returns null, a NOPAppender must be returned");
        // No error is logged in this path (the code only logs on exception).
        assertTrue(context.getStatusManager().getCopyOfStatusList().isEmpty(), "No error status should be added when the factory returns null");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void whenKeyIsNull_andFactoryReturnsNull_thenNOPAppenderReturned() throws Exception {
        // GIVEN
        when(factory.buildAppender(context, null)).thenReturn(null);
        // WHEN
        Appender<Object> result = tracker.callBuildComponent(null);
        // THEN
        assertNotNull(result, "Result must not be null");
        assertTrue(result instanceof NOPAppender, "A null key with a null‑returning factory should still yield a NOPAppender");
        assertTrue(context.getStatusManager().getCopyOfStatusList().isEmpty(), "No error should be logged when the factory simply returns null");
    }

    @Test
    void whenKeyIsNull_andFactoryThrowsException_thenErrorLoggedAndNOPAppenderReturned() throws Exception {
        // GIVEN
        when(factory.buildAppender(context, null)).thenThrow(new JoranException("boom"));
        // WHEN
        Appender<Object> result = tracker.callBuildComponent(null);
        // THEN
        assertNotNull(result, "Result must not be null");
        assertTrue(result instanceof NOPAppender, "When the factory throws for a null key, a NOPAppender must be returned");
        // The error message must contain the literal string "null".
        StatusManager sm = context.getStatusManager();
        boolean found = sm.getCopyOfStatusList().stream().anyMatch(s -> s.getLevel() == Status.ERROR && s.getMessage().contains("null"));
        assertTrue(found, "An error status containing the string \"null\" should be recorded");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void whenAppenderFactoryIsNull_thenNullPointerExceptionIsThrown() {
        // GIVEN a tracker whose factory reference is null
        TestAppenderTracker nullFactoryTracker = new TestAppenderTracker(context, null);
        String key = "any-key";
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> nullFactoryTracker.callBuildComponent(key), "Calling buildComponent with a null factory should propagate a NullPointerException");
    }
}