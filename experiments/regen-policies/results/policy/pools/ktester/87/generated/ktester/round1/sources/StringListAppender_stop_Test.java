package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.AppenderBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.Layout;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Method;
import java.util.List;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StringListAppender_stop_Test {

    private StringListAppender<String> appender;

    @Mock
    private Layout<String> mockLayout;

    @Mock
    private Context mockContext;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test
        appender = new StringListAppender<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side‑effects
        if (appender.isStarted()) {
            appender.stop();
        }
    }

    @Test
    void stopShouldSetStartedFlagToFalse() {
        // GIVEN – the appender is started
        appender.start();
        assertTrue(appender.isStarted(), "Precondition: appender must be started");
        // WHEN – stop is invoked
        appender.stop();
        // THEN – the appender reports it is no longer started
        assertFalse(appender.isStarted(), "Appender should be stopped after calling stop()");
    }

    @Test
    void stopShouldNotModifyCollectedStrings() {
        // GIVEN – some strings have been appended (simulated by direct access)
        appender.strList.add("first");
        appender.strList.add("second");
        assertEquals(2, appender.strList.size());
        // WHEN – stop is called
        appender.stop();
        // THEN – the internal list remains unchanged
        assertEquals(2, appender.strList.size(), "Calling stop() must not alter the stored string list");
        assertEquals("first", appender.strList.get(0));
        assertEquals("second", appender.strList.get(1));
    }

    @Test
    void stopWhenNeverStartedShouldLeaveAppenderStopped() {
        // GIVEN – appender has never been started
        assertFalse(appender.isStarted(), "Precondition: appender must be stopped");
        // WHEN – stop is invoked
        appender.stop();
        // THEN – still not started and no exception is thrown
        assertFalse(appender.isStarted(), "Appender should remain stopped");
    }

    @Test
    void stopIsIdempotentWhenCalledTwiceAfterStart() {
        // GIVEN – appender started
        appender.start();
        assertTrue(appender.isStarted());
        // WHEN – stop called twice
        appender.stop();
        // second invocation should be a no‑op
        appender.stop();
        // THEN – still not started and no exception
        assertFalse(appender.isStarted(), "Appender must be stopped after first stop");
    }

    @Test
    void stopPreservesLayoutWhenStarted() {
        // GIVEN – a mock Layout is set and appender is started
        appender.setLayout(mockLayout);
        appender.start();
        Layout<String> before = appender.getLayout();
        // WHEN – stop is invoked
        appender.stop();
        // THEN – layout reference is unchanged
        assertSame(before, appender.getLayout(), "Layout instance must be preserved after stop()");
    }

    @Test
    void stopPreservesLayoutWhenNeverStarted() {
        // GIVEN – layout set but appender never started
        appender.setLayout(mockLayout);
        Layout<String> before = appender.getLayout();
        // WHEN – stop is invoked
        appender.stop();
        // THEN – layout reference is unchanged
        assertSame(before, appender.getLayout(), "Layout instance must be preserved even if stop() is called before start()");
    }

    @Test
    void stopDoesNotClearStringListAfterAppendingEvents() throws Exception {
        // GIVEN – a layout that formats events as "fmt:<event>"
        when(mockLayout.doLayout(any())).thenAnswer(invocation -> {
            Object ev = invocation.getArgument(0);
            return "fmt:" + ev;
        });
        appender.setLayout(mockLayout);
        appender.start();
        // Use reflection to invoke the protected append method
        Method appendMethod = StringListAppender.class.getDeclaredMethod("append", Object.class);
        appendMethod.setAccessible(true);
        appendMethod.invoke(appender, "event1");
        appendMethod.invoke(appender, "event2");
        List<String> beforeStop = List.copyOf(appender.strList);
        assertEquals(2, beforeStop.size());
        assertEquals("fmt:event1", beforeStop.get(0));
        assertEquals("fmt:event2", beforeStop.get(1));
        // WHEN – stop is called
        appender.stop();
        // THEN – string list is unchanged
        assertEquals(beforeStop, appender.strList, "String list must retain formatted events after stop()");
        assertFalse(appender.isStarted(), "Appender must be stopped");
    }

    @Test
    void secondStopDoesNotAlterStringList() throws Exception {
        // GIVEN – same setup as previous test
        when(mockLayout.doLayout(any())).thenAnswer(invocation -> "fmt:" + invocation.getArgument(0));
        appender.setLayout(mockLayout);
        appender.start();
        Method appendMethod = StringListAppender.class.getDeclaredMethod("append", Object.class);
        appendMethod.setAccessible(true);
        appendMethod.invoke(appender, "eventA");
        List<String> afterFirstAppend = List.copyOf(appender.strList);
        assertEquals(1, afterFirstAppend.size());
        // First stop
        appender.stop();
        assertFalse(appender.isStarted());
        // WHEN – stop called again
        appender.stop();
        // THEN – list unchanged
        assertEquals(afterFirstAppend, appender.strList, "String list must stay unchanged after a second stop()");
    }

    @Test
    void multipleStartStopCyclesMaintainStateAndCollectedStrings() throws Exception {
        // GIVEN – a layout that simply returns the event string
        when(mockLayout.doLayout(any())).thenAnswer(invocation -> invocation.getArgument(0));
        appender.setLayout(mockLayout);
        Method appendMethod = StringListAppender.class.getDeclaredMethod("append", Object.class);
        appendMethod.setAccessible(true);
        // Cycle 1
        appender.start();
        appendMethod.invoke(appender, "c1e1");
        appender.stop();
        assertFalse(appender.isStarted());
        // Cycle 2
        appender.start();
        appendMethod.invoke(appender, "c2e1");
        appendMethod.invoke(appender, "c2e2");
        appender.stop();
        assertFalse(appender.isStarted());
        // Cycle 3 (extra stop to test idempotence)
        appender.start();
        appendMethod.invoke(appender, "c3e1");
        appender.stop();
        // idempotent extra call
        appender.stop();
        assertFalse(appender.isStarted());
        // THEN – all formatted strings are present and order is preserved
        List<String> expected = List.of("c1e1", "c2e1", "c2e2", "c3e1");
        assertEquals(expected, appender.strList, "All strings from every start/stop cycle must be retained");
    }

    @Test
    void stopPreservesAppenderName() {
        // GIVEN – a name is set before start
        String originalName = "myStringListAppender";
        appender.setName(originalName);
        appender.start();
        // WHEN – stop is invoked
        appender.stop();
        // THEN – name unchanged
        assertEquals(originalName, appender.getName(), "Appender name must remain unchanged after stop()");
    }

    @Test
    void stopPreservesContextReference() {
        // GIVEN – a mock Context is injected
        appender.setContext(mockContext);
        appender.start();
        // WHEN – stop is invoked
        appender.stop();
        // THEN – same Context instance is retained
        assertSame(mockContext, appender.getContext(), "Context reference must be preserved after stop()");
    }
}
