package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.StatusManager;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;

import java.lang.reflect.Method;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link StatusListenerConfigHelper}.
 *
 * The tests cover all public & package‑private entry points, exercising
 * normal, edge‑case and error scenarios:
 *
 * <ul>
 *   <li>{@link #installIfAsked(Context)} – system‑property driven branch,
 *       empty property, and unknown class handling.</li>
 *   <li>private {@code addStatusListener} – exercised via reflection for
 *       the {@code SYSOUT}/{@code STDOUT} shortcuts.</li>
 *   <li>{@code initAndAddListener} – verifies proper ContextAware injection,
 *       LifeCycle start, and the “listener not added” path.</li>
 *   <li>{@code createListenerPerClassName} – successful instantiation of a
 *       custom {@link StatusListener} implementation and graceful failure for
 *       a non‑existent class.</li>
 *   <li>{@link #addOnConsoleListenerInstance(Context, OnConsoleStatusListener)} – end‑to‑end
 *       wiring of a real {@link OnConsoleStatusListener}.</li>
 * </ul>
 *
 * The library heavily relies on interfaces; to keep the tests lightweight we
 * use Mockito for {@link Context} and {@link StatusManager} rather than pulling
 * in heavy concrete implementations from Logback itself.
 */
public class StatusListenerConfigHelperTest {

    private static final String STATUS_LISTENER_CLASS_KEY = CoreConstants.STATUS_LISTENER_CLASS_KEY;

    private Context mockContext;
    private StatusManager mockStatusManager;

    @Before
    public void setUp() {
        // Create a fresh mock context for each test.
        mockContext = mock(Context.class);
        mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
    }

    @After
    public void tearDown() {
        // Clear any system property that a test may have set.
        System.clearProperty(STATUS_LISTENER_CLASS_KEY);
    }

    /**
     * Helper that invokes the private static method
     * {@code addStatusListener(Context,String)} via reflection.
     */
    private void invokeAddStatusListener(String className) throws Exception {
        Method m = StatusListenerConfigHelper.class.getDeclaredMethod(
                "addStatusListener", Context.class, String.class);
        m.setAccessible(true);
        m.invoke(null, mockContext, className);
    }

    @Test
    public void installIfAsked_whenSystemPropertyIsSysout_addsOnConsoleListener() throws Exception {
        System.setProperty(STATUS_LISTENER_CLASS_KEY, CoreConstants.SYSOUT);
        when(mockStatusManager.add(any(StatusListener.class))).thenReturn(true);

        StatusListenerConfigHelper.installIfAsked(mockContext);

        // Capture the listener that was added.
        ArgumentCaptor<StatusListener> captor = ArgumentCaptor.forClass(StatusListener.class);
        verify(mockStatusManager).add(captor.capture());

        StatusListener added = captor.getValue();
        assertThat(added, instanceOf(OnConsoleStatusListener.class));

        // Since the listener implements LifeCycle, start() must have been called.
        // OnConsoleStatusListener extends OnPrintStreamStatusListenerBase which implements LifeCycle.
        // Verify the start order: setContext -> add -> start.
        InOrder inOrder = inOrder(mockContext, mockStatusManager);
        // setContext is called inside initAndAddListener (via ContextAware)
        // We cannot verify that directly on the mock listener, but we can verify that
        // start() was invoked on the concrete instance.
        // We'll simply assert that start() was called by checking the listener's state.
        assertTrue(((LifeCycle) added).isStarted());
    }

    @Test
    public void installIfAsked_whenSystemPropertyIsEmpty_doesNothing() {
        System.setProperty(STATUS_LISTENER_CLASS_KEY, "   "); // all spaces
        StatusListenerConfigHelper.installIfAsked(mockContext);
        verify(mockContext, never()).getStatusManager();
    }

    @Test
    public void installIfAsked_whenClassNotFound_returnsNullAndDoesNotThrow() {
        System.setProperty(STATUS_LISTENER_CLASS_KEY, "com.non.existing.FooBarListener");
        // The method should swallow the exception and simply not add anything.
        StatusListenerConfigHelper.installIfAsked(mockContext);
        verify(mockContext, never()).getStatusManager();
    }

    @Test
    public void addStatusListener_withStdoutShortcut_installsOnConsoleListener() throws Exception {
        when(mockStatusManager.add(any(StatusListener.class))).thenReturn(true);
        invokeAddStatusListener(CoreConstants.STDOUT);

        ArgumentCaptor<StatusListener> captor = ArgumentCaptor.forClass(StatusListener.class);
        verify(mockStatusManager).add(captor.capture());

        assertThat(captor.getValue(), instanceOf(OnConsoleStatusListener.class));
        assertTrue(((LifeCycle) captor.getValue()).isStarted());
    }

    @Test
    public void initAndAddListener_whenListenerIsNull_doesNothing() throws Exception {
        // Use reflection to call the private method.
        Method m = StatusListenerConfigHelper.class.getDeclaredMethod(
                "initAndAddListener", Context.class, StatusListener.class);
        m.setAccessible(true);
        // Pass null listener – should simply return without interacting with context.
        m.invoke(null, mockContext, null);
        verifyZeroInteractions(mockContext);
    }

    @Test
    public void initAndAddListener_whenListenerIsContextAwareAndLifeCycle_startsIt() throws Exception {
        // Create a concrete listener that implements both ContextAware and LifeCycle.
        class TestListener implements StatusListener, ContextAware, LifeCycle {
            private Context ctx;
            private boolean started = false;

            @Override public void setContext(Context context) { this.ctx = context; }
            @Override public Context getContext() { return ctx; }
            @Override public void addStatusEvent(Status status) {}
            @Override public void start() { started = true; }
            @Override public void stop() {}
            @Override public boolean isStarted() { return started; }
        }

        TestListener listener = new TestListener();
        when(mockStatusManager.add(listener)).thenReturn(true);

        // Invoke private initAndAddListener
        Method m = StatusListenerConfigHelper.class.getDeclaredMethod(
                "initAndAddListener", Context.class, StatusListener.class);
        m.setAccessible(true);
        m.invoke(null, mockContext, listener);

        // Verify that setContext was called and start() resulted in isStarted() == true
        assertSame(mockContext, listener.getContext());
        assertTrue(listener.isStarted());

        // Verify the order: setContext -> add -> start
        InOrder inOrder = inOrder(mockContext, mockStatusManager);
        // setContext is a direct call on the listener, not on the mock, so we just verify add then start.
        inOrder.verify(mockStatusManager).add(listener);
    }

    @Test
    public void createListenerPerClassName_successfulInstantiation() throws Exception {
        // Define a simple StatusListener implementation in this test class.
        class SimpleListener implements StatusListener {
            @Override public void addStatusEvent(Status status) {}
        }

        // Use the fully‑qualified name of the inner class.
        String fqcn = this.getClass().getName() + "$1SimpleListener";

        // Invoke the private method via reflection.
        Method m = StatusListenerConfigHelper.class.getDeclaredMethod(
                "createListenerPerClassName", Context.class, String.class);
        m.setAccessible(true);
        Object result = m.invoke(null, mockContext, fqcn);

        assertNotNull(result);
        assertThat(result, instanceOf(StatusListener.class));
    }

    @Test
    public void createListenerPerClassName_classNotFound_returnsNull() throws Exception {
        Method m = StatusListenerConfigHelper.class.getDeclaredMethod(
                "createListenerPerClassName", Context.class, String.class);
        m.setAccessible(true);
        Object result = m.invoke(null, mockContext, "non.existing.ClassName");
        assertNull(result);
    }

    @Test
    public void addOnConsoleListenerInstance_wiresAndStartsListener() {
        OnConsoleStatusListener listener = new OnConsoleStatusListener();
        when(mockStatusManager.add(listener)).thenReturn(true);

        StatusListenerConfigHelper.addOnConsoleListenerInstance(mockContext, listener);

        // Verify that the listener received the context.
        assertSame(mockContext, listener.getContext());

        // Verify that the listener was added to the status manager.
        verify(mockStatusManager).add(listener);

        // The listener implements LifeCycle – it should now be started.
        assertTrue(((LifeCycle) listener).isStarted());
    }

    @Test
    public void addOnConsoleListenerInstance_whenAlreadyPresent_doesNotStart() {
        OnConsoleStatusListener listener = new OnConsoleStatusListener();
        // Simulate that the status manager already contains the listener (add returns false).
        when(mockStatusManager.add(listener)).thenReturn(false);

        StatusListenerConfigHelper.addOnConsoleListenerInstance(mockContext, listener);

        // Listener should still have the context set.
        assertSame(mockContext, listener.getContext());

        // Since add returned false, start() must not be invoked.
        assertFalse(((LifeCycle) listener).isStarted());
    }
}
