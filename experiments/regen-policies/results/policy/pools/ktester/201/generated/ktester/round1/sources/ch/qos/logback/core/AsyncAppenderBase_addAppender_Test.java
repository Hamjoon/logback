package ch.qos.logback.core;

import ch.qos.logback.core.helpers.NOPAppender;
import ch.qos.logback.core.read.ListAppender;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mockito;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class AsyncAppenderBase_addAppender_Test {

    private Context context;

    private AsyncAppenderBase<Integer> asyncAppender;

    private ListAppender<Integer> listAppender;

    private ListAppender<Integer> secondAppender;

    private OnConsoleStatusListener consoleListener;

    @BeforeEach
    void setupBeforeEach() {
        // --------------------------------------------------------------
        // Context and status infrastructure
        // --------------------------------------------------------------
        context = new ContextBase();
        consoleListener = new OnConsoleStatusListener();
        consoleListener.setContext(context);
        context.getStatusManager().add(consoleListener);
        consoleListener.start();
        // --------------------------------------------------------------
        // AsyncAppenderBase under test
        // --------------------------------------------------------------
        asyncAppender = new AsyncAppenderBase<>();
        asyncAppender.setContext(context);
        // We deliberately do NOT start the async appender here – the tests
        // verify that addAppender works both before and after start().
        // --------------------------------------------------------------
        // Concrete ListAppender instances used for the “real” path
        // --------------------------------------------------------------
        listAppender = new ListAppender<>();
        listAppender.setContext(context);
        listAppender.setName("first");
        listAppender.start();
        secondAppender = new ListAppender<>();
        secondAppender.setContext(context);
        secondAppender.setName("second");
        secondAppender.start();
    }

    @AfterEach
    void teardownAfterEach() {
        // Stop any components that may have been started during a test.
        if (asyncAppender.isStarted()) {
            asyncAppender.stop();
        }
        listAppender.stop();
        secondAppender.stop();
        consoleListener.stop();
    }

    /**
     * Helper that counts status messages containing the given substring.
     */
    private int matchCount(String substr) {
        return (int) context.getStatusManager().getCopyOfStatusList().stream().filter(s -> s.getMessage() != null && s.getMessage().contains(substr)).count();
    }

    @Test
    @DisplayName("addAppender attaches the first appender")
    void testFirstAppenderIsAttached() {
        // -----------------------------------------------------------------
        // When the first appender is added
        // -----------------------------------------------------------------
        asyncAppender.addAppender(listAppender);
        // -----------------------------------------------------------------
        // Then it can be retrieved via getAppender(name) and no warnings
        // -----------------------------------------------------------------
        Appender<Integer> retrieved = asyncAppender.getAppender("first");
        assertNotNull(retrieved, "The first appender should be attached");
        assertSame(listAppender, retrieved, "The attached appender should be the same instance");
        // No warning about multiple appenders should have been emitted.
        assertEquals(0, matchCount("One and only one appender may be attached to AsyncAppender."), "No warning about multiple appenders should be present");
    }

    @Test
    @DisplayName("addAppender rejects a second appender and logs a warning")
    void testSecondAppenderIsRejected() {
        // -----------------------------------------------------------------
        // Given a first appender already attached
        // -----------------------------------------------------------------
        asyncAppender.addAppender(listAppender);
        // -----------------------------------------------------------------
        // When a second appender is added
        // -----------------------------------------------------------------
        asyncAppender.addAppender(secondAppender);
        // -----------------------------------------------------------------
        // Then the original appender stays attached, the second is not,
        // and a warning is recorded.
        // -----------------------------------------------------------------
        Appender<Integer> stillAttached = asyncAppender.getAppender("first");
        assertNotNull(stillAttached, "Original appender must remain attached");
        assertSame(listAppender, stillAttached, "Original appender instance must be unchanged");
        assertNull(asyncAppender.getAppender("second"), "A second appender must not be attached");
        int warnCount = matchCount("One and only one appender may be attached to AsyncAppender.");
        assertTrue(warnCount >= 1, "A warning about attaching more than one appender should have been logged");
    }

    @Test
    @DisplayName("addAppender behaves identically after the async appender has been started")
    void testAddAppenderAfterStart() {
        // -----------------------------------------------------------------
        // Use Mockito mocks to keep the test lightweight
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Appender<Integer> mockAppender1 = (Appender<Integer>) Mockito.mock(Appender.class);
        Mockito.when(mockAppender1.getName()).thenReturn("mock1");
        @SuppressWarnings("unchecked")
        Appender<Integer> mockAppender2 = (Appender<Integer>) Mockito.mock(Appender.class);
        Mockito.when(mockAppender2.getName()).thenReturn("mock2");
        // -----------------------------------------------------------------
        // Attach the first mock appender BEFORE starting – AsyncAppenderBase
        // requires at least one attached appender to start successfully.
        // -----------------------------------------------------------------
        asyncAppender.addAppender(mockAppender1);
        // -----------------------------------------------------------------
        // Start the async appender now that it has an attached appender.
        // -----------------------------------------------------------------
        asyncAppender.start();
        assertTrue(asyncAppender.isStarted(), "AsyncAppenderBase should be started");
        // -----------------------------------------------------------------
        // Verify that the first mock appender is indeed attached.
        // -----------------------------------------------------------------
        Appender<Integer> retrieved = asyncAppender.getAppender("mock1");
        assertNotNull(retrieved, "First mock appender should be attached after start");
        assertSame(mockAppender1, retrieved, "Attached mock appender should be the same instance");
        // -----------------------------------------------------------------
        // Attempt to add a second mock appender – it must be rejected.
        // -----------------------------------------------------------------
        asyncAppender.addAppender(mockAppender2);
        assertNull(asyncAppender.getAppender("mock2"), "Second mock appender must not be attached");
        // Verify that a warning was emitted (same message as in the real‑appender test)
        int warnCount = matchCount("One and only one appender may be attached to AsyncAppender.");
        assertTrue(warnCount >= 1, "A warning about multiple appenders should have been logged after start");
    }
}
