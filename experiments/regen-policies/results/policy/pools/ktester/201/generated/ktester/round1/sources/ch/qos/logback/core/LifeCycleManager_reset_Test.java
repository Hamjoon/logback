package ch.qos.logback.core;

import ch.qos.logback.core.spi.LifeCycle;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LifeCycleManager_reset_Test {

    private LifeCycleManager manager;

    @Mock
    private LifeCycle // will report isStarted() == true
    startedComponent;

    @Mock
    private LifeCycle // will report isStarted() == false
    stoppedComponent;

    /**
     * The registered components. The set is wrapped in a synchronized view because
     * {@link #reset()} makes a copy of it while iterating.
     */
    private final Set<LifeCycle> components = Collections.synchronizedSet(new HashSet<>());

    @BeforeEach
    void setupBeforeEach() {
        manager = new LifeCycleManager();
        // Configure the basic mocks
        when(startedComponent.isStarted()).thenReturn(true);
        when(stoppedComponent.isStarted()).thenReturn(false);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse
        manager = null;
    }

    private static Stream<Arguments> multipleComponentsProvider() {
        LifeCycle c1 = mock(LifeCycle.class);
        LifeCycle c2 = mock(LifeCycle.class);
        LifeCycle c3 = mock(LifeCycle.class);
        // Scenario: two started, one stopped
        return Stream.of(Arguments.of(List.of(c1, c2, c3), List.of(true, true, false), 2));
    }

    @Test
    void resetShouldStopStartedComponents() {
        // given
        manager.register(startedComponent);
        // when
        manager.reset();
        // then
        verify(startedComponent, times(1)).isStarted();
        verify(startedComponent, times(1)).stop();
    }

    @Test
    void resetShouldNotStopComponentsThatAreNotStarted() {
        // given
        manager.register(stoppedComponent);
        // when
        manager.reset();
        // then
        verify(stoppedComponent, times(1)).isStarted();
        verify(stoppedComponent, never()).stop();
    }

    @Test
    void resetShouldClearAllRegisteredComponents() throws Exception {
        // given
        manager.register(startedComponent);
        manager.register(stoppedComponent);
        // when
        manager.reset();
        // then – after reset the manager should no longer hold the components.
        // Verify via reflection that the internal set is empty.
        assertTrue(getComponentsSet().isEmpty(), "components set must be empty after successful reset");
        // Verify that a second reset does not invoke stop() again.
        // clear previous interactions
        reset(startedComponent, stoppedComponent);
        // second reset – nothing should happen
        manager.reset();
        verify(startedComponent, never()).stop();
        verify(stoppedComponent, never()).stop();
    }

    /**
     * Helper that returns the private {@code components} set via reflection.
     */
    @SuppressWarnings("unchecked")
    private Set<LifeCycle> getComponentsSet() throws Exception {
        Field f = LifeCycleManager.class.getDeclaredField("components");
        f.setAccessible(true);
        return (Set<LifeCycle>) f.get(manager);
    }

    @Test
    void resetWhenNoComponentsRegisteredDoesNothing() throws Exception {
        // No registration at all.
        // when
        manager.reset();
        // then – internal set stays empty and no LifeCycle method is called.
        assertTrue(getComponentsSet().isEmpty(),
                "components set must stay empty when reset is called without registration");
        // No interactions because there are no mocks.
        verifyNoInteractions(startedComponent, stoppedComponent);
    }

    @Test
    void resetShouldClearSetEvenWhenOnlyStoppedComponentsAreRegistered() throws Exception {
        // given
        manager.register(stoppedComponent);
        // when
        manager.reset();
        // then – stopped component should not be stopped, but the set must be cleared.
        verify(stoppedComponent, times(1)).isStarted();
        verify(stoppedComponent, never()).stop();
        assertTrue(getComponentsSet().isEmpty(),
                "components set must be cleared even when components are not started");
    }

    @ParameterizedTest(name = "{index}: started={0}, stopped={1}, expectedStops={2}")
    @MethodSource("multipleComponentsProvider")
    void resetStopsOnlyStartedComponents(List<LifeCycle> components,
                                         List<Boolean> startedFlags,
                                         int expectedStops) throws Exception {
        // Register each component and configure its isStarted() return value.
        for (int i = 0; i < components.size(); i++) {
            LifeCycle comp = components.get(i);
            when(comp.isStarted()).thenReturn(startedFlags.get(i));
            manager.register(comp);
        }
        // when
        manager.reset();
        // then – verify stop() called exactly on the started components.
        for (int i = 0; i < components.size(); i++) {
            LifeCycle comp = components.get(i);
            verify(comp, times(1)).isStarted();
            if (startedFlags.get(i)) {
                verify(comp, times(1)).stop();
            } else {
                verify(comp, never()).stop();
            }
        }
        assertEquals(0, getComponentsSet().size(),
                "components set must be empty after reset");
        // total number of stop() invocations must match expectation
        long totalStops = components.stream()
                .filter(c -> {
                    try {
                        return c.isStarted();
                    } catch (Exception e) {
                        return false;
                    }
                })
                .count();
        assertEquals(expectedStops, totalStops,
                "expected number of started components does not match");
    }

    @Test
    void secondResetPerformsNoActionsWhenSetIsAlreadyEmpty() throws Exception {
        // given – register a started component and reset once
        manager.register(startedComponent);
        manager.reset();
        // when – call reset again
        // clear previous interactions
        reset(startedComponent);
        manager.reset();
        // then – no further stop() should be invoked
        verify(startedComponent, never()).stop();
    }

    @Test
    void resetPropagatesExceptionFromStopAndLeavesSetPartiallyIntact() throws Exception {
        // given – two started components; first throws on stop()
        LifeCycle first = mock(LifeCycle.class);
        LifeCycle second = mock(LifeCycle.class);
        when(first.isStarted()).thenReturn(true);
        when(second.isStarted()).thenReturn(true);
        doThrow(new RuntimeException("stop failure")).when(first).stop();
        manager.register(first);
        manager.register(second);
        // when – first reset should throw
        RuntimeException thrown = assertThrows(RuntimeException.class, manager::reset,
                "reset() must propagate RuntimeException from component.stop()");
        assertEquals("stop failure", thrown.getMessage());
        // then – because the exception aborts the method, the internal set has NOT been cleared
        assertFalse(getComponentsSet().isEmpty(),
                "components set must retain entries when stop() throws");
        // Reset interactions to verify second attempt
        reset(first, second);
        when(first.isStarted()).thenReturn(true);
        when(second.isStarted()).thenReturn(true);
        doThrow(new RuntimeException("stop failure")).when(first).stop();
        // when – second reset should again propagate the exception
        RuntimeException secondThrown = assertThrows(RuntimeException.class, manager::reset);
        assertEquals("stop failure", secondThrown.getMessage());
        // then – both components have been asked again
        // once per reset call
        verify(first, times(2)).isStarted();
        // stop attempted twice, each time throws
        verify(first, times(2)).stop();
        // second component also queried twice
        verify(second, times(2)).isStarted();
        // stop called only once (first reset aborted before reaching it)
        verify(second, times(1)).stop();
    }

    @Test
    void resetPropagatesExceptionFromIsStartedAndDoesNotClearSet() throws Exception {
        // given – component that throws when isStarted() is invoked
        LifeCycle faulty = mock(LifeCycle.class);
        doThrow(new RuntimeException("isStarted failure")).when(faulty).isStarted();
        manager.register(faulty);
        // when – reset should propagate the exception
        RuntimeException thrown = assertThrows(RuntimeException.class, manager::reset,
                "reset() must propagate RuntimeException from component.isStarted()");
        assertEquals("isStarted failure", thrown.getMessage());
        // then – the internal set must still contain the component
        assertFalse(getComponentsSet().isEmpty(),
                "components set must remain unchanged when isStarted() throws");
        // Reset interactions and verify a second reset also throws
        reset(faulty);
        RuntimeException secondThrown = assertThrows(RuntimeException.class, manager::reset);
        assertEquals("isStarted failure", secondThrown.getMessage());
        // called once per reset attempt
        verify(faulty, times(2)).isStarted();
        // stop() should never be invoked
        verify(faulty, never()).stop();
    }
}