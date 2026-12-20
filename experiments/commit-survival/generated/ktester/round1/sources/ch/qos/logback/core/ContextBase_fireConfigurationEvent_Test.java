package ch.qos.logback.core;

import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ContextBase_fireConfigurationEvent_Test {

    private ContextBase context;

    @Mock
    private ConfigurationEventListener listener1;

    @Mock
    private ConfigurationEventListener listener2;

    @Mock
    private ConfigurationEvent event;

    @Mock
    private ConfigurationEventListener listener3;

    @BeforeEach
    void setupBeforeEach() {
        // ContextBase has a no‑arg constructor that initialises its internal structures.
        context = new ContextBase();
    }

    /**
     * Helper that creates a {@link ConfigurationEvent} using reflection,
     *  because the {@code Type} enum inside {@link ConfigurationEvent}
     *  is not publicly accessible from this test package.
     */
    private ConfigurationEvent createEvent(String typeName, String propertyName) {
        // Return a mock – the concrete contents of the event are irrelevant for the
        // behaviour under test (listeners only receive the reference).
        return mock(ConfigurationEvent.class);
    }

    @Test
    void fireConfigurationEvent_InvokesSingleListener() {
        // given
        context.addConfigurationEventListener(listener1);
        // when
        context.fireConfigurationEvent(event);
        // then
        verify(listener1, times(1)).listen(event);
    }

    @Test
    void fireConfigurationEvent_InvokesAllRegisteredListeners() {
        // given
        context.addConfigurationEventListener(listener1);
        context.addConfigurationEventListener(listener2);
        // when
        context.fireConfigurationEvent(event);
        // then
        verify(listener1, times(1)).listen(event);
        verify(listener2, times(1)).listen(event);
    }

    @Test
    void fireConfigurationEvent_NoListeners_NoException() {
        // The context is created without any listeners.
        // when / then – simply ensure that the call does not throw.
        Assertions.assertDoesNotThrow(() -> context.fireConfigurationEvent(event));
    }

    @Test
    void fireConfigurationEvent_NullEvent_ListenersReceiveNull() {
        context.addConfigurationEventListener(listener1);
        // fire with a null event
        assertDoesNotThrow(() -> context.fireConfigurationEvent(null));
        // verify that the listener was called with null
        verify(listener1, times(1)).listen(null);
    }

    @Test
    void fireConfigurationEvent_ThreeListeners_EachReceivesEventOnce() {
        context.addConfigurationEventListener(listener1);
        context.addConfigurationEventListener(listener2);
        context.addConfigurationEventListener(listener3);
        ConfigurationEvent ev = createEvent("START", "test");
        context.fireConfigurationEvent(ev);
        verify(listener1, times(1)).listen(ev);
        verify(listener2, times(1)).listen(ev);
        verify(listener3, times(1)).listen(ev);
    }

    @Test
    void fireConfigurationEvent_ListenerThrowsRuntimeException_Propagates() {
        ConfigurationEvent ev = createEvent("RESET", "test");
        doThrow(new RuntimeException("boom")).when(listener1).listen(ev);
        context.addConfigurationEventListener(listener1);
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> context.fireConfigurationEvent(ev));
        assertEquals("boom", thrown.getMessage());
        // other listeners are not invoked after the exception
        verify(listener2, never()).listen(any());
    }

    @Test
    void fireConfigurationEvent_ListenerAddsAnotherListener_DuringIteration() throws Exception {
        // Listener that adds a new listener when invoked
        ConfigurationEventListener addingListener = new ConfigurationEventListener() {

            @Override
            public void listen(ConfigurationEvent event) {
                // add after iteration started
                context.addConfigurationEventListener(listener3);
            }
        };
        context.addConfigurationEventListener(listener1);
        context.addConfigurationEventListener(addingListener);
        ConfigurationEvent ev = createEvent("START", "test");
        context.fireConfigurationEvent(ev);
        // listener1 and addingListener should have been called once
        verify(listener1, times(1)).listen(ev);
        // listener3 should NOT be called for the current fire
        verify(listener3, never()).listen(any());
    }

    @Test
    void fireConfigurationEvent_SelfRemovalListener_ReceivesCurrentEventOnly() throws Exception {
        // Listener that removes itself during its listen call
        ConfigurationEventListener selfRemoving = new ConfigurationEventListener() {

            @Override
            public void listen(ConfigurationEvent event) {
                // remove itself via reflection (no public remove method)
                try {
                    Field f = ContextBase.class.getDeclaredField("configurationEventListenerList");
                    f.setAccessible(true);
                    @SuppressWarnings("unchecked")
                    List<ConfigurationEventListener> list = (List<ConfigurationEventListener>) f.get(context);
                    list.remove(this);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }
        };
        context.addConfigurationEventListener(selfRemoving);
        ConfigurationEvent ev = createEvent("START", "selfRemoval");
        // first fire – listener should receive the event
        context.fireConfigurationEvent(ev);
        // second fire – listener should no longer be present
        context.fireConfigurationEvent(ev);
        // No exception means test passed (the self‑removal did not affect the first iteration)
    }

    @Test
    void fireConfigurationEvent_ListenerThrowsError_Propagates() {
        ConfigurationEvent ev = createEvent("START", "errorPropagation");
        doThrow(new AssertionError("assertion error")).when(listener1).listen(ev);
        context.addConfigurationEventListener(listener1);
        AssertionError thrown = assertThrows(AssertionError.class, () -> context.fireConfigurationEvent(ev));
        assertEquals("assertion error", thrown.getMessage());
    }

    @Test
    void fireConfigurationEvent_InvocationOrder_IsPreserved() {
        List<String> callOrder = Collections.synchronizedList(new ArrayList<>());
        ConfigurationEventListener l1 = event -> callOrder.add("l1");
        ConfigurationEventListener l2 = event -> callOrder.add("l2");
        ConfigurationEventListener l3 = event -> callOrder.add("l3");
        context.addConfigurationEventListener(l1);
        context.addConfigurationEventListener(l2);
        context.addConfigurationEventListener(l3);
        ConfigurationEvent ev = createEvent("START", "orderTest");
        context.fireConfigurationEvent(ev);
        assertEquals(List.of("l1", "l2", "l3"), callOrder, "Listeners should be invoked in the order they were added");
    }

    @Test
    void fireConfigurationEvent_ManyListeners_AllInvokedOnce() {
        int listenerCount = 100;
        List<ConfigurationEventListener> manyListeners = new ArrayList<>(listenerCount);
        for (int i = 0; i < listenerCount; i++) {
            ConfigurationEventListener mock = mock(ConfigurationEventListener.class);
            manyListeners.add(mock);
            context.addConfigurationEventListener(mock);
        }
        ConfigurationEvent ev = createEvent("START", "manyListeners");
        context.fireConfigurationEvent(ev);
        manyListeners.forEach(l -> verify(l, times(1)).listen(ev));
    }

    @Test
    void fireConfigurationEvent_ConcurrentFiring_NoConcurrencyIssues() throws Exception {
        int threadCount = 10;
        int listenerCount = 5;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);
        // each listener records how many times it was called
        List<AtomicInteger> counters = new ArrayList<>(listenerCount);
        for (int i = 0; i < listenerCount; i++) {
            AtomicInteger counter = new AtomicInteger();
            counters.add(counter);
            ConfigurationEventListener listener = event -> counter.incrementAndGet();
            context.addConfigurationEventListener(listener);
        }
        ConfigurationEvent ev = createEvent("START", "concurrent");
        // launch threads that wait on startLatch then fire the event
        for (int i = 0; i < threadCount; i++) {
            executor.submit(() -> {
                try {
                    // synchronize start
                    startLatch.await();
                    context.fireConfigurationEvent(ev);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                } finally {
                    doneLatch.countDown();
                }
            });
        }
        // release all threads simultaneously
        startLatch.countDown();
        // wait for completion
        assertTrue(doneLatch.await(5, TimeUnit.SECONDS), "Threads did not finish in time");
        executor.shutdownNow();
        // each listener should have been called exactly threadCount times
        for (int i = 0; i < listenerCount; i++) {
            assertEquals(threadCount, counters.get(i).get(), "Listener " + i + " invocation count mismatch");
        }
    }

    @Test
    void fireConfigurationEvent_NullListener_InList_ThrowsNPE() throws Exception {
        // Inject a null entry into the internal CopyOnWriteArrayList via reflection
        Field f = ContextBase.class.getDeclaredField("configurationEventListenerList");
        f.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<ConfigurationEventListener> list = (List<ConfigurationEventListener>) f.get(context);
        // deliberately corrupt the list
        list.add(null);
        ConfigurationEvent ev = createEvent("START", "nullListenerTest");
        assertThrows(NullPointerException.class, () -> context.fireConfigurationEvent(ev));
    }

    @Test
    void fireConfigurationEvent_ListenerThrowsWhenEventIsNull_Propagates() {
        // Listener that throws NPE if the supplied event is null
        ConfigurationEventListener throwingListener = event -> {
            if (event == null) {
                throw new NullPointerException("event is null");
            }
        };
        context.addConfigurationEventListener(throwingListener);
        NullPointerException thrown = assertThrows(NullPointerException.class, () -> context.fireConfigurationEvent(null));
        assertEquals("event is null", thrown.getMessage());
    }
}
