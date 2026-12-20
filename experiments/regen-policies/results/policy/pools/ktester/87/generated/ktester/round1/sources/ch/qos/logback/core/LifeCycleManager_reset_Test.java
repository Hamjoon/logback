package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.spi.LifeCycle;
import java.lang.reflect.Field;
import java.util.HashSet;
import java.util.Set;
// <-- added import
import java.util.ConcurrentModificationException;

@ExtendWith(MockitoExtension.class)
class LifeCycleManager_reset_Test {

    private LifeCycleManager manager;

    @BeforeEach
    void setupBeforeEach() {
        manager = new LifeCycleManager();
    }

    @Test
    void resetStopsStartedComponentsAndClearsCollection() {
        // given
        LifeCycle component = mock(LifeCycle.class);
        when(component.isStarted()).thenReturn(true);
        manager.register(component);
        // when
        manager.reset();
        // then
        verify(component, times(1)).stop();
        // After reset the manager should no longer hold the component.
        // Calling reset again must not trigger another stop().
        manager.reset();
        verifyNoMoreInteractions(component);
    }

    @Test
    void resetDoesNotStopNonStartedComponentsButStillClearsCollection() {
        // given
        LifeCycle component = mock(LifeCycle.class);
        when(component.isStarted()).thenReturn(false);
        manager.register(component);
        // when
        manager.reset();
        // then
        verify(component, never()).stop();
        assertTrue(getComponentsSet().isEmpty(), "components set must be empty after reset");
        // second reset must be a no‑op
        manager.reset();
        verifyNoMoreInteractions(component);
    }

    /* --------------------------------------------------------------------- *
     * Helper to inspect the private {@code components} field via reflection.
     * --------------------------------------------------------------------- */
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
    void resetWhenNoComponents() {
        // No components have been registered.
        assertTrue(getComponentsSet().isEmpty(), "pre‑condition: components set must be empty");
        // reset must not throw and must leave the set empty.
        assertDoesNotThrow(() -> manager.reset());
        assertTrue(getComponentsSet().isEmpty(), "post‑condition: components set must remain empty");
    }

    @Test
    void resetWithStartedComponent() {
        LifeCycle component = mock(LifeCycle.class);
        when(component.isStarted()).thenReturn(true);
        manager.register(component);
        manager.reset();
        verify(component, times(1)).stop();
        assertTrue(getComponentsSet().isEmpty(), "components set should be cleared after resetting a started component");
    }

    @Test
    void resetWithStoppedComponent() {
        LifeCycle component = mock(LifeCycle.class);
        when(component.isStarted()).thenReturn(false);
        manager.register(component);
        manager.reset();
        verify(component, never()).stop();
        assertTrue(getComponentsSet().isEmpty(), "components set should be cleared after resetting a stopped component");
    }

    @Test
    void resetWithMixedComponents() {
        // two started, one not started
        LifeCycle started1 = mock(LifeCycle.class);
        LifeCycle started2 = mock(LifeCycle.class);
        LifeCycle notStarted = mock(LifeCycle.class);
        when(started1.isStarted()).thenReturn(true);
        when(started2.isStarted()).thenReturn(true);
        when(notStarted.isStarted()).thenReturn(false);
        manager.register(started1);
        manager.register(started2);
        manager.register(notStarted);
        manager.reset();
        verify(started1, times(1)).stop();
        verify(started2, times(1)).stop();
        verify(notStarted, never()).stop();
        assertTrue(getComponentsSet().isEmpty(), "all components must be removed after reset, regardless of start state");
    }

    @Test
    void resetWhenComponentStopThrows() {
        LifeCycle faulty = mock(LifeCycle.class);
        when(faulty.isStarted()).thenReturn(true);
        doThrow(new RuntimeException("stop failure")).when(faulty).stop();
        manager.register(faulty);
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> manager.reset(), "exception from component.stop() must propagate");
        assertEquals("stop failure", thrown.getMessage());
        // The manager must retain the component because the iteration aborted.
        assertEquals(1, getComponentsSet().size(), "components set must remain unchanged when stop() throws");
    }

    @Test
    void resetIdempotent() {
        LifeCycle compA = mock(LifeCycle.class);
        LifeCycle compB = mock(LifeCycle.class);
        when(compA.isStarted()).thenReturn(true);
        when(compB.isStarted()).thenReturn(true);
        manager.register(compA);
        manager.register(compB);
        // first reset – should stop both and clear the set
        manager.reset();
        verify(compA, times(1)).stop();
        verify(compB, times(1)).stop();
        assertTrue(getComponentsSet().isEmpty(), "set must be empty after first reset");
        // second reset – nothing should happen, no further interactions
        manager.reset();
        verifyNoMoreInteractions(compA, compB);
        assertTrue(getComponentsSet().isEmpty(), "set must stay empty after second reset");
    }

    @Test
    void resetWhenComponentIsStartedThrowsOnIsStarted() {
        LifeCycle bad = mock(LifeCycle.class);
        when(bad.isStarted()).thenThrow(new RuntimeException("isStarted failure"));
        manager.register(bad);
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> manager.reset(), "exception from isStarted() must propagate");
        assertEquals("isStarted failure", thrown.getMessage());
        // The manager must keep the component because the loop never completed.
        assertEquals(1, getComponentsSet().size(), "components set must remain unchanged when isStarted() throws");
    }

    @Test
    void resetWhenComponentIsNull() throws Exception {
        // Directly inject a null entry into the private set.
        Set<LifeCycle> set = getComponentsSet();
        set.add(null);
        // Ensure the set now contains a null reference.
        assertTrue(set.contains(null));
        // reset should throw NPE when trying to call isStarted() on null.
        assertThrows(NullPointerException.class, () -> manager.reset(), "null component should cause NullPointerException");
        // After the exception the null entry should still be present.
        assertTrue(getComponentsSet().contains(null), "null entry must remain because reset aborted");
    }

    @Test
    void resetWhenComponentStopModifiesSet() {
        // Component that registers a new component during stop()
        LifeCycle mutating = mock(LifeCycle.class);
        LifeCycle newComp = mock(LifeCycle.class);
        when(mutating.isStarted()).thenReturn(true);
        // stop() registers a new component -> causes ConcurrentModificationException
        doAnswer(invocation -> {
            manager.register(newComp);
            return null;
        }).when(mutating).stop();
        manager.register(mutating);
        // The iteration is over a HashSet; modifying it during iteration triggers CME.
        assertThrows(ConcurrentModificationException.class, () -> manager.reset(), "modifying the set during iteration must propagate ConcurrentModificationException");
        // The original component may have been removed before the exception was thrown,
        // but the set is in an indeterminate state; we only assert that it is not empty.
        assertFalse(getComponentsSet().isEmpty(), "components set should not be empty after concurrent modification");
    }
}
