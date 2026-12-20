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
     * Simple utility to count status messages containing a given substring.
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

//     @Test
//     @DisplayName("Exception from getName() on first attachment propagates and leaves state untouched")
//     void getNameThrowsOnFirstAttachment() throws Exception {
//         @SuppressWarnings("unchecked")
//         Appender<Integer> badAppender = mock(Appender.class);
//         when(badAppender.getName()).thenThrow(new IllegalStateException("boom"));
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> asyncAppenderBase.addAppender(badAppender));
//         assertEquals("boom", ex.getMessage());
//         assertEquals(0, getAppendedCount(asyncAppenderBase));
//         assertFalse(asyncAppenderBase.iteratorForAppenders().hasNext());
//         assertEquals(0, statusChecker.matchCount("Attaching appender named"));
//         assertEquals(0, statusChecker.matchCount("One and only one appender may be attached to AsyncAppender."));
//     }

//     @Test
//     @DisplayName("Exception from getName() on additional attachment propagates, original stays attached")
//     void getNameThrowsOnAdditionalAttachment() throws Exception {
//         asyncAppenderBase.addAppender(firstAppender);
//         assertTrue(asyncAppenderBase.isAttached(firstAppender));
//         assertEquals(1, getAppendedCount(asyncAppenderBase));
//         @SuppressWarnings("unchecked")
//         Appender<Integer> badAppender = mock(Appender.class);
//         when(badAppender.getName()).thenThrow(new RuntimeException("unexpected"));
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> asyncAppenderBase.addAppender(badAppender));
//         assertEquals("unexpected", ex.getMessage());
//         assertEquals(1, getAppendedCount(asyncAppenderBase));
//         assertTrue(asyncAppenderBase.isAttached(firstAppender));
//         assertFalse(asyncAppenderBase.isAttached(badAppender));
//         assertEquals(0, statusChecker.matchCount("One and only one appender may be attached to AsyncAppender."));
//         assertEquals(1, statusChecker.matchCount("Attaching appender named [first]"));
//     }

//     @Test
//     @DisplayName("Internal AppenderAttachableImpl.addAppender throws, exception bubbles and state unchanged")
//     void internalAaiAddAppenderThrows() throws Exception {
//         @SuppressWarnings("unchecked")
//         AppenderAttachableImpl<Integer> aaiMock = mock(AppenderAttachableImpl.class);
//         doThrow(new IllegalArgumentException("bad attach")).when(aaiMock).addAppender(any());
//         setPrivateField(asyncAppenderBase, "aai", aaiMock);
//         @SuppressWarnings("unchecked")
//         Appender<Integer> goodAppender = mock(Appender.class);
//         when(goodAppender.getName()).thenReturn("GOOD");
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> asyncAppenderBase.addAppender(goodAppender));
//         assertEquals("bad attach", ex.getMessage());
//         assertEquals(0, getAppendedCount(asyncAppenderBase));
//         assertFalse(asyncAppenderBase.iteratorForAppenders().hasNext());
//         assertEquals(0, statusChecker.matchCount("Attaching appender named"));
//         assertEquals(0, statusChecker.matchCount("One and only one appender may be attached to AsyncAppender."));
//     }

//     @ParameterizedTest(name = "Repeated additional attachment #{index}")
//     @ValueSource(ints = { 2, 3, 4 })
//     @DisplayName("Multiple subsequent attempts keep only the first appender")
//     void multipleSubsequentAttempts(int attemptNumber) {
//         asyncAppenderBase.addAppender(firstAppender);
//         assertTrue(asyncAppenderBase.isAttached(firstAppender));
//         assertEquals(1, getAppendedCount(asyncAppenderBase));
//         for (int i = 0; i < attemptNumber; i++) {
//             Appender<Integer> extra = mock(Appender.class);
//             when(extra.getName()).thenReturn("extra-" + i);
//             asyncAppenderBase.addAppender(extra);
//         }
//         assertEquals(1, getAppendedCount(asyncAppenderBase));
//         assertTrue(asyncAppenderBase.isAttached(firstAppender));
//         // Two WARN messages per rejected appender (one for the warning itself and one for the "Attaching appender named" attempt)
//         assertEquals(2 * attemptNumber, statusChecker.matchCount("One and only one appender may be attached to AsyncAppender."), "Expected two WARN messages per rejected appender");
//     }
}