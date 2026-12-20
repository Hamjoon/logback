package ch.qos.logback.core;

import ch.qos.logback.core.helpers.NOPAppender;
import ch.qos.logback.core.read.ListAppender;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.spi.AppenderAttachableImpl;
import ch.qos.logback.core.spi.AppenderAttachable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.util.Iterator;
import static org.junit.jupiter.api.Assertions.*;
// corrected import
// any() matcher
import static org.mockito.ArgumentMatchers.any;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;

@ExtendWith(MockitoExtension.class)
class AsyncAppenderBase_addAppender_Test {

    // -----------------------------------------------------------------------
    static Context context;

    static OnConsoleStatusListener consoleListener;

    static StatusChecker statusChecker;

    // -----------------------------------------------------------------------
    AsyncAppenderBase<Integer> asyncAppenderBase;

    ListAppender<Integer> firstAppender;

    ListAppender<Integer> secondAppender;

    /**
     * Utility to count status messages containing a given substring.
     */
    static class StatusChecker {

        private final Context context;

        StatusChecker(Context context) {
            this.context = context;
        }

        /**
         * Returns the number of status entries whose formatted message contains the given text.
         */
        int matchCount(String text) {
            StatusManager sm = context.getStatusManager();
            int count = 0;
            for (Status s : sm.getCopyOfStatusList()) {
                if (s.getMessage() != null && s.getMessage().contains(text)) {
                    count++;
                }
            }
            return count;
        }
    }

    // -----------------------------------------------------------------------
    @BeforeAll
    static void setupBeforeAll() {
        // Global context and status infrastructure
        context = new ContextBase();
        consoleListener = new OnConsoleStatusListener();
        consoleListener.setContext(context);
        context.getStatusManager().add(consoleListener);
        consoleListener.start();
        statusChecker = new StatusChecker(context);
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh AsyncAppenderBase for each test
        asyncAppenderBase = new AsyncAppenderBase<>();
        // AsyncAppenderBase internally starts with a NOPAppender already attached.
        // For the purpose of these tests we want a clean slate: no attached
        // appenders and a zero appenderCount.
        setPrivateField(asyncAppenderBase, "appenderCount", 0);
        setPrivateField(asyncAppenderBase, "aai", new AppenderAttachableImpl<>());
        // Two distinct ListAppender instances
        firstAppender = new ListAppender<>();
        secondAppender = new ListAppender<>();
        // Configure appenders
        firstAppender.setContext(context);
        firstAppender.setName("first");
        firstAppender.start();
        secondAppender.setContext(context);
        secondAppender.setName("second");
        secondAppender.start();
        // Attach context to the async appender
        asyncAppenderBase.setContext(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Stop everything that might have been started during the test
        if (asyncAppenderBase.isStarted()) {
            asyncAppenderBase.stop();
        }
        firstAppender.stop();
        secondAppender.stop();
    }

    @AfterAll
    static void teardownAfterAll() {
        // Clean up the global status listener
        consoleListener.stop();
    }

    /**
     * Retrieves the private {@code appenderCount} field via reflection.
     */
    private int getAppendedCount(AsyncAppenderBase<?> asyncAppender) {
        try {
            Field f = AsyncAppenderBase.class.getDeclaredField("appenderCount");
            f.setAccessible(true);
            return f.getInt(asyncAppender);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Sets a private field on the given object using reflection.
     */
    private void setPrivateField(Object target, String fieldName, Object value) {
        try {
            Field f = AsyncAppenderBase.class.getDeclaredField(fieldName);
            f.setAccessible(true);
            f.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    @DisplayName("First appender is attached without warnings")
    void firstAppenderIsAttached() {
        // when
        asyncAppenderBase.addAppender(firstAppender);
        // then
        Assertions.assertTrue(asyncAppenderBase.isAttached(firstAppender), "The first appender should be attached to the AsyncAppenderBase");
        // No warning about multiple appenders should have been emitted
        Assertions.assertEquals(0, statusChecker.matchCount("One and only one appender may be attached to AsyncAppender."), "No warning about multiple appenders should be present");
    }

    @Test
    @DisplayName("Adding a second appender logs a warning and does not attach it")
    void secondAppenderIsRejectedWithWarning() {
        // given – attach the first appender
        asyncAppenderBase.addAppender(firstAppender);
        Assertions.assertTrue(asyncAppenderBase.isAttached(firstAppender));
        // when – attempt to attach a second appender
        asyncAppenderBase.addAppender(secondAppender);
        // then – the second appender must NOT be attached
        Assertions.assertFalse(asyncAppenderBase.isAttached(secondAppender), "A second appender must not be attached to the AsyncAppenderBase");
        // and – a warning should have been recorded
        Assertions.assertEquals(1, statusChecker.matchCount("One and only one appender may be attached to AsyncAppender."), "A warning about multiple appenders should be logged exactly once");
    }

    @Test
    @DisplayName("addAppender(null) throws NullPointerException and leaves state untouched")
    void nullAppenderThrowsNPE() throws Exception {
        NullPointerException npe = assertThrows(NullPointerException.class, () -> asyncAppenderBase.addAppender(null));
        assertNotNull(npe);
        assertEquals(0, getAppendedCount(asyncAppenderBase));
        assertFalse(asyncAppenderBase.iteratorForAppenders().hasNext());
        assertEquals(0, statusChecker.matchCount("One and only one appender may be attached to AsyncAppender."));
        assertEquals(0, statusChecker.matchCount("Attaching appender named"));
    }
}
