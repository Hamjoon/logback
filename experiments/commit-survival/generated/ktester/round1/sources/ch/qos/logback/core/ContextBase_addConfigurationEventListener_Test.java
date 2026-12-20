package ch.qos.logback.core;

import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ContextBase_addConfigurationEventListener_Test {

    private ContextBase context;

    @Mock
    private ConfigurationEventListener listener1;

    @Mock
    private ConfigurationEventListener listener2;

    @Mock
    private ConfigurationEvent configurationEvent;

    /* --------------------------------------------------------------------- *
     * Simple concrete implementation of ConfigurationEventListener used in
     * tests that need a real instance (non‑mock, non‑lambda).
     * --------------------------------------------------------------------- */
    private static class TestListener implements ConfigurationEventListener {

        @Override
        public void listen(ConfigurationEvent event) {
            // No‑op implementation – the test only cares about storage, not behavior.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Each test gets a fresh ContextBase instance.
        context = new ContextBase();
    }

    @Test
    void singleListenerIsNotified() {
        // given
        context.addConfigurationEventListener(listener1);
        // when
        context.fireConfigurationEvent(configurationEvent);
        // then
        verify(listener1, times(1)).listen(configurationEvent);
    }

    @Test
    void multipleListenersAreAllNotified() {
        // given
        context.addConfigurationEventListener(listener1);
        context.addConfigurationEventListener(listener2);
        // when
        context.fireConfigurationEvent(configurationEvent);
        // then
        verify(listener1, times(1)).listen(configurationEvent);
        verify(listener2, times(1)).listen(configurationEvent);
    }

    @Test
    void addingSameListenerMultipleTimesResultsInMultipleInvocations() {
        // given
        context.addConfigurationEventListener(listener1);
        // add again
        context.addConfigurationEventListener(listener1);
        // when
        context.fireConfigurationEvent(configurationEvent);
        // then
        // The CopyOnWriteArrayList used internally allows duplicates,
        // therefore the listener should be called twice.
        verify(listener1, times(2)).listen(configurationEvent);
    }

    /* --------------------------------------------------------------------- *
     * Helper to obtain the internal listener list via reflection.
     * --------------------------------------------------------------------- */
    @SuppressWarnings("unchecked")
    private List<ConfigurationEventListener> getInternalListenerList() throws Exception {
        Field field = ContextBase.class.getDeclaredField("configurationEventListenerList");
        field.setAccessible(true);
        return (List<ConfigurationEventListener>) field.get(context);
    }

    @Test
    void addSingleNonNullListener_isStoredInInternalList() throws Exception {
        // given
        ConfigurationEventListener testListener = new TestListener();
        // when
        context.addConfigurationEventListener(testListener);
        // then
        List<ConfigurationEventListener> list = getInternalListenerList();
        assertEquals(1, list.size(), "List size should be 1 after adding one listener");
        assertSame(testListener, list.get(0), "Stored listener should be the same instance that was added");
    }

    @Test
    void addSecondListener_preservesInsertionOrder() throws Exception {
        // given
        ConfigurationEventListener first = new TestListener();
        ConfigurationEventListener second = new TestListener();
        // when
        context.addConfigurationEventListener(first);
        context.addConfigurationEventListener(second);
        // then
        List<ConfigurationEventListener> list = getInternalListenerList();
        assertEquals(2, list.size(), "List size should be 2 after adding two listeners");
        assertSame(first, list.get(0), "First element should be the first listener added");
        assertSame(second, list.get(1), "Second element should be the second listener added");
    }

    @Test
    void addNullListener_isAcceptedAndStored() throws Exception {
        // when
        context.addConfigurationEventListener(null);
        // then
        List<ConfigurationEventListener> list = getInternalListenerList();
        assertEquals(1, list.size(), "List size should increase even when null is added");
        assertNull(list.get(0), "The stored element should be null");
    }

    @Test
    void addDuplicateListener_isStoredTwice() throws Exception {
        // given
        ConfigurationEventListener dup = new TestListener();
        // when
        context.addConfigurationEventListener(dup);
        // duplicate
        context.addConfigurationEventListener(dup);
        // then
        List<ConfigurationEventListener> list = getInternalListenerList();
        assertEquals(2, list.size(), "List size should be 2 after adding the same listener twice");
        assertSame(dup, list.get(0), "First entry should be the duplicate listener");
        assertSame(dup, list.get(1), "Second entry should also be the same duplicate listener");
    }

    @Test
    void addLambdaListener_isStoredAndInvoked() throws Exception {
        // given: a lambda that forwards the call to a mock for verification
        ConfigurationEventListener lambdaListener = (event) -> listener1.listen(event);
        // when
        context.addConfigurationEventListener(lambdaListener);
        context.fireConfigurationEvent(configurationEvent);
        // then
        // Verify that the lambda indeed delegated to listener1
        verify(listener1, times(1)).listen(configurationEvent);
        // Also verify internal storage
        List<ConfigurationEventListener> list = getInternalListenerList();
        assertEquals(1, list.size(), "List should contain exactly one lambda listener");
        assertSame(lambdaListener, list.get(0), "Stored listener should be the lambda instance");
    }

    @Test
    void addDynamicProxyListener_isStoredAndInvoked() throws Exception {
        // given: a dynamic proxy that forwards calls to a mock
        InvocationHandler handler = (proxy, method, args) -> {
            // we only care about listen
            if ("listen".equals(method.getName())) {
                listener2.listen((ConfigurationEvent) args[0]);
                // InvocationHandler must return an Object
                return null;
            }
            return null;
        };
        ConfigurationEventListener proxyListener = (ConfigurationEventListener) Proxy.newProxyInstance(ConfigurationEventListener.class.getClassLoader(), new Class[] { ConfigurationEventListener.class }, handler);
        // when
        context.addConfigurationEventListener(proxyListener);
        context.fireConfigurationEvent(configurationEvent);
        // then
        verify(listener2, times(1)).listen(configurationEvent);
        // Verify internal list contains the proxy instance
        List<ConfigurationEventListener> list = getInternalListenerList();
        assertEquals(1, list.size(), "List should contain exactly one proxy listener");
        assertSame(proxyListener, list.get(0), "Stored listener should be the proxy instance");
    }
}
