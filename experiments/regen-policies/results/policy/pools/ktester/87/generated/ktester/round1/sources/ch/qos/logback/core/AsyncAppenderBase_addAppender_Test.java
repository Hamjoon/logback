package ch.qos.logback.core;

import ch.qos.logback.core.helpers.NOPAppender;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Iterator;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.status.StatusUtil;
// corrected import
// import ch.qos.logback.core.status.StatusChecker;

// corrected import
@ExtendWith(MockitoExtension.class)
class AsyncAppenderBase_addAppender_Test {

    private Context context;

    private AsyncAppenderBase<Integer> asyncAppender;

//     private StatusChecker statusChecker;

    private OnConsoleStatusListener consoleListener;

    @Mock
    private Appender<Integer> mockAppender1;

    @Mock
    private Appender<Integer> mockAppender2;

    @BeforeEach
    void setupBeforeEach() {
        // ----- Context & status infrastructure -----
        context = new ContextBase();
        consoleListener = new OnConsoleStatusListener();
        consoleListener.setContext(context);
        context.getStatusManager().add(consoleListener);
        consoleListener.start();
//         statusChecker = new StatusChecker(context);
        // ----- AsyncAppenderBase under test -----
        asyncAppender = new AsyncAppenderBase<>();
        asyncAppender.setContext(context);
        // ----- Mocks -----
        // Give each mock a distinct name so that getAppender(name) can be used.
        // Mockito does not call real methods, therefore we need to stub getName().
        when(mockAppender1.getName()).thenReturn("first");
        when(mockAppender2.getName()).thenReturn("second");
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the async appender is stopped after each test to avoid thread leakage.
        if (asyncAppender.isStarted()) {
            asyncAppender.stop();
        }
    }

    @Test
    void firstAppenderIsAttachedAndInfoIsLogged() {
        // when
        asyncAppender.addAppender(mockAppender1);
        // then
        assertSame(mockAppender1, asyncAppender.getAppender("first"), "The first appender should be attached to AsyncAppenderBase");
        assertTrue(statusChecker.matchCount("Attaching appender named \\[first\\]") > 0, "An INFO status about attaching the appender must be recorded");
        assertEquals(0, statusChecker.matchCount("One and only one appender may be attached"), "No WARN about multiple appenders should be recorded");
    }

    @Test
    void secondAppenderIsIgnoredAndWarnIsLogged() {
        // given
        asyncAppender.addAppender(mockAppender1);
        // when
        asyncAppender.addAppender(mockAppender2);
        // then
        assertNull(asyncAppender.getAppender("second"), "A second appender must not be attached to AsyncAppenderBase");
        assertSame(mockAppender1, asyncAppender.getAppender("first"), "The original appender must remain attached");
        assertTrue(statusChecker.matchCount("One and only one appender may be attached") > 0, "A WARN status about only one appender being allowed must be recorded");
        assertTrue(statusChecker.matchCount("Ignoring additional appender named \\[second\\]") > 0, "A WARN status about ignoring the additional appender must be recorded");
    }

    @Test
    void nullAppenderAdditionThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> asyncAppender.addAppender(null), "Adding a null appender should throw NullPointerException");
        assertEquals(0, asyncAppender.appenderCount, "Appender count must remain 0 after failed null addition");
    }

    @Test
    void duplicateNameAppenderIsRejectedLikeAnySecondAppender() {
        // first appender (name "FILE")
        Appender<Integer> first = mock(Appender.class);
        when(first.getName()).thenReturn("FILE");
        asyncAppender.addAppender(first);
        // second appender with the SAME name
        Appender<Integer> second = mock(Appender.class);
        when(second.getName()).thenReturn("FILE");
        asyncAppender.addAppender(second);
        // verify only the first is attached
        assertSame(first, asyncAppender.getAppender("FILE"), "The original appender should remain attached");
        assertNull(asyncAppender.getAppender("second"), "The second appender (even with duplicate name) must not be attached");
        assertTrue(statusChecker.matchCount("One and only one appender may be attached") > 0, "WARN about single‑appender restriction must be logged");
        assertTrue(statusChecker.matchCount("Ignoring additional appender named \\[FILE\\]") > 0, "WARN about ignoring the additional appender must be logged");
    }

    @Test
    void appenderCountInvariantAfterFailedAdd() {
        asyncAppender.addAppender(mockAppender1);
        assertEquals(1, asyncAppender.appenderCount, "Appender count should be 1 after first addition");
        asyncAppender.addAppender(mockAppender2);
        assertEquals(1, asyncAppender.appenderCount, "Appender count must stay 1 after a rejected second addition");
        assertSame(mockAppender1, asyncAppender.getAppender("first"));
        assertNull(asyncAppender.getAppender("second"));
    }

    @Test
    void warningMessageContentVerification() {
        asyncAppender.addAppender(mockAppender1);
        asyncAppender.addAppender(mockAppender2);
        assertTrue(statusChecker.matchCount("One and only one appender may be attached to AsyncAppender") > 0, "First warning about single‑appender rule must be logged");
        assertTrue(statusChecker.matchCount("Ignoring additional appender named \\[second\\]") > 0, "Second warning about ignoring the extra appender must be logged");
        assertEquals(0, statusChecker.matchCount("Attaching appender named \\[second\\]"), "No INFO should be logged for the rejected second appender");
    }

    @Test
    void exceptionThrowingAppenderPropagatesAndLeavesStateUntouched() {
        Appender<Integer> explodingAppender = mock(Appender.class);
        when(explodingAppender.getName()).thenThrow(new IllegalStateException("boom"));
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> asyncAppender.addAppender(explodingAppender), "Exception from getName() should propagate");
        assertEquals("boom", thrown.getMessage());
        assertEquals(0, statusChecker.getStatusList().size(), "No status messages should be logged when the first appender throws");
        assertEquals(0, asyncAppender.appenderCount, "Appender count must stay 0 after exception during first addition");
        assertNull(asyncAppender.getAppender("FAIL"), "No appender should be stored after the exception");
    }
}