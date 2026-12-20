package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.spi.LifeCycle;
import org.mockito.stubbing.Answer;
import java.lang.reflect.Field;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;
// <-- added import
import java.util.ConcurrentModificationException;

@ExtendWith(MockitoExtension.class)
class LifeCycleManager_reset_Test {

    private LifeCycleManager manager;

    @Mock
    private LifeCycle // will report isStarted() == true
    startedComponent;

    @Mock
    private LifeCycle // will report isStarted() == false
    notStartedComponent;

    @BeforeEach
    void setupBeforeEach() {
        manager = new LifeCycleManager();
        // Configure mock behaviours
        when(startedComponent.isStarted()).thenReturn(true);
        when(notStartedComponent.isStarted()).thenReturn(false);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure no lingering interactions affect other tests.
        manager = null;
    }

    @Test
    void resetStopsOnlyStartedComponents() {
        // given
        manager.register(startedComponent);
        manager.register(notStartedComponent);
        // when
        manager.reset();
        // then
        // The started component must be stopped exactly once.
        verify(startedComponent, times(1)).stop();
        // The not‑started component must never be stopped.
        verify(notStartedComponent, never()).stop();
        // After reset the manager should no longer hold any components.
        // Register a new mock and reset again; only the new mock should be affected.
        LifeCycle newComponent = mock(LifeCycle.class);
        when(newComponent.isStarted()).thenReturn(true);
        manager.register(newComponent);
        manager.reset();
        verify(newComponent, times(1)).stop();
        // No further interactions with the original mocks.
        verifyNoMoreInteractions(startedComponent, notStartedComponent);
    }

    @Test
    void resetWhenNoComponentsRegisteredDoesNotThrow() {
        // given – manager with an empty component set
        // when / then – should complete without exception
        assertDoesNotThrow(() -> manager.reset());
        assertTrue(getComponentsSet().isEmpty());
    }

    /**
     * Helper that uses reflection to obtain the private {@code components} set.
     */
    @SuppressWarnings("unchecked")
    private Set<LifeCycle> getComponentsSet() {
        try {
            Field f = LifeCycleManager.class.getDeclaredField("components");
            f.setAccessible(true);
            return (Set<LifeCycle>) f.get(manager);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void resetSingleStartedComponent() {
        manager.register(startedComponent);
        manager.reset();
        verify(startedComponent, times(1)).stop();
        assertTrue(getComponentsSet().isEmpty(), "components set must be empty after reset");
    }

    @Test
    void resetSingleNotStartedComponent() {
        manager.register(notStartedComponent);
        manager.reset();
        verify(notStartedComponent, never()).stop();
        assertTrue(getComponentsSet().isEmpty(), "components set must be empty after reset");
    }

    @Test
    void resetMixedStartedAndNotStartedComponents() {
        // create a mixture of mocks
        LifeCycle s1 = mock(LifeCycle.class);
        LifeCycle s2 = mock(LifeCycle.class);
        LifeCycle n1 = mock(LifeCycle.class);
        when(s1.isStarted()).thenReturn(true);
        when(s2.isStarted()).thenReturn(true);
        when(n1.isStarted()).thenReturn(false);
        manager.register(s1);
        manager.register(n1);
        manager.register(s2);
        manager.reset();
        verify(s1, times(1)).stop();
        verify(s2, times(1)).stop();
        verify(n1, never()).stop();
        assertTrue(getComponentsSet().isEmpty(), "components set must be empty after reset");
    }

    @Test
    void resetAllStartedComponents() {
        LifeCycle c1 = mock(LifeCycle.class);
        LifeCycle c2 = mock(LifeCycle.class);
        LifeCycle c3 = mock(LifeCycle.class);
        when(c1.isStarted()).thenReturn(true);
        when(c2.isStarted()).thenReturn(true);
        when(c3.isStarted()).thenReturn(true);
        manager.register(c1);
        manager.register(c2);
        manager.register(c3);
        manager.reset();
        verify(c1, times(1)).stop();
        verify(c2, times(1)).stop();
        verify(c3, times(1)).stop();
        assertTrue(getComponentsSet().isEmpty(), "components set must be empty after reset");
    }

    @Test
    void resetAllNotStartedComponents() {
        LifeCycle c1 = mock(LifeCycle.class);
        LifeCycle c2 = mock(LifeCycle.class);
        LifeCycle c3 = mock(LifeCycle.class);
        LifeCycle c4 = mock(LifeCycle.class);
        when(c1.isStarted()).thenReturn(false);
        when(c2.isStarted()).thenReturn(false);
        when(c3.isStarted()).thenReturn(false);
        when(c4.isStarted()).thenReturn(false);
        manager.register(c1);
        manager.register(c2);
        manager.register(c3);
        manager.register(c4);
        manager.reset();
        verify(c1, never()).stop();
        verify(c2, never()).stop();
        verify(c3, never()).stop();
        verify(c4, never()).stop();
        assertTrue(getComponentsSet().isEmpty(), "components set must be empty after reset");
    }

    @Test
    void resetIdempotence() {
        // first reset
        manager.register(startedComponent);
        // register same mock twice for simplicity
        manager.register(startedComponent);
        manager.reset();
        // each registration triggers a stop
        verify(startedComponent, times(2)).stop();
        assertTrue(getComponentsSet().isEmpty(), "components set must be empty after first reset");
        // second reset – nothing should happen
        // should be a no‑op
        manager.reset();
        // No additional interactions with the mock
        verifyNoMoreInteractions(startedComponent);
        assertTrue(getComponentsSet().isEmpty(), "components set must remain empty after second reset");
    }

    @Test
    void resetWhenComponentStopThrowsException() {
        LifeCycle comp1 = mock(LifeCycle.class);
        LifeCycle comp2 = mock(LifeCycle.class);
        LifeCycle comp3 = mock(LifeCycle.class);
        when(comp1.isStarted()).thenReturn(true);
        when(comp2.isStarted()).thenReturn(true);
        when(comp3.isStarted()).thenReturn(true);
        // comp2.stop() will throw
        doThrow(new RuntimeException("stop failure")).when(comp2).stop();
        manager.register(comp1);
        manager.register(comp2);
        manager.register(comp3);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> manager.reset());
        assertEquals("stop failure", ex.getMessage());
        // comp1 should have been stopped, comp2 threw, comp3 never reached
        verify(comp1, times(1)).stop();
        verify(comp2, times(1)).stop();
        verify(comp3, never()).stop();
        // Because clear() is never reached, the internal set still contains all three components
        Set<LifeCycle> set = getComponentsSet();
        assertEquals(3, set.size(), "components set should remain unchanged when an exception aborts reset");
    }

    @Test
    void resetWhenComponentIsStartedThrowsException() {
        LifeCycle comp1 = mock(LifeCycle.class);
        LifeCycle comp2 = mock(LifeCycle.class);
        LifeCycle comp3 = mock(LifeCycle.class);
        when(comp1.isStarted()).thenReturn(true);
        when(comp2.isStarted()).thenThrow(new RuntimeException("isStarted failure"));
        // never reached
        when(comp3.isStarted()).thenReturn(true);
        manager.register(comp1);
        manager.register(comp2);
        manager.register(comp3);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> manager.reset());
        assertEquals("isStarted failure", ex.getMessage());
        // comp1 should have been stopped before the exception
        verify(comp1, times(1)).stop();
        // comp2.stop() never called because isStarted threw
        verify(comp2, never()).stop();
        // comp3 never processed
        verify(comp3, never()).stop();
        // The internal set is unchanged because clear() was not executed
        Set<LifeCycle> set = getComponentsSet();
        assertEquals(3, set.size(), "components set should remain unchanged when isStarted throws");
    }

    @Test
    void resetWhenNullComponentIsRegistered() {
        // Register a null entry directly (the public API does not forbid it)
        manager.register(null);
        NullPointerException npe = assertThrows(NullPointerException.class, () -> manager.reset());
        // The NPE originates from trying to invoke isStarted() on null
        assertNotNull(npe);
        // The set still contains the null element because clear() was not reached
        Set<LifeCycle> set = getComponentsSet();
        assertEquals(1, set.size());
        assertTrue(set.contains(null), "set should still contain the null component");
    }

    @Test
    void resetWhenComponentStopCausesConcurrentModification() {
        LifeCycle problematic = mock(LifeCycle.class);
        when(problematic.isStarted()).thenReturn(true);
        // The stop() implementation removes itself from the manager's internal set,
        // which will trigger a ConcurrentModificationException during iteration.
        doAnswer((Answer<Void>) invocation -> {
            Set<LifeCycle> internal = getComponentsSet();
            internal.remove(problematic);
            return null;
        }).when(problematic).stop();
        manager.register(problematic);
        // add a second, normal component
        manager.register(startedComponent);
        // Expect ConcurrentModificationException to propagate
        assertThrows(ConcurrentModificationException.class, () -> manager.reset());
        // The internal set may be left in an inconsistent state; we only assert that
        // the manager is still usable after the exception (e.g., we can register another component)
        LifeCycle another = mock(LifeCycle.class);
        when(another.isStarted()).thenReturn(true);
        assertDoesNotThrow(() -> manager.register(another));
    }

    @Test
    void resetAfterReregisteringComponentsPostReset() {
        // First registration and reset
        manager.register(startedComponent);
        manager.reset();
        verify(startedComponent, times(1)).stop();
        assertTrue(getComponentsSet().isEmpty(), "set must be empty after first reset");
        // Register new components
        LifeCycle newStarted = mock(LifeCycle.class);
        LifeCycle newNotStarted = mock(LifeCycle.class);
        when(newStarted.isStarted()).thenReturn(true);
        when(newNotStarted.isStarted()).thenReturn(false);
        manager.register(newStarted);
        manager.register(newNotStarted);
        // Second reset
        manager.reset();
        verify(newStarted, times(1)).stop();
        verify(newNotStarted, never()).stop();
        assertTrue(getComponentsSet().isEmpty(), "set must be empty after second reset");
    }
}
