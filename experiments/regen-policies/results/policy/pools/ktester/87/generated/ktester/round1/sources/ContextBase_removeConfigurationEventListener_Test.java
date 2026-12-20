package ch.qos.logback.core;

import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.List;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ContextBase_removeConfigurationEventListener_Test {

    private ContextBase context;

    @Mock
    ConfigurationEventListener mockListener;

    @Mock
    ConfigurationEvent mockEvent;

    /**
     * Simple implementation of {@link ConfigurationEventListener} used for testing.
     */
    private static class TestListener implements ConfigurationEventListener {

        private final String name;

        TestListener(String name) {
            this.name = name;
        }

        @Override
        public void listen(ConfigurationEvent event) {
            // No‑op for the purpose of these tests.
        }

        @Override
        public String toString() {
            return "TestListener{" + "name='" + name + '\'' + '}';
        }

        // Equality based on the name to make assertions clearer.
        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof TestListener))
                return false;
            TestListener that = (TestListener) o;
            return name.equals(that.name);
        }

        @Override
        public int hashCode() {
            return name.hashCode();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // A fresh ContextBase for each test ensures isolation.
        context = new ContextBase();
    }

    /**
     * Supplies arguments for {@link #removeConfigurationEventListener_behaviour(TestListener, boolean, String)}.
     *
     * @return a stream of arguments: listener instance, whether it should be added before removal,
     *         and a human‑readable description.
     */
    private static Stream<Arguments> removeListenerProvider() {
        return Stream.of(// Case 1: listener added then removed
        Arguments.of(new TestListener("listener1"), true, "Adds a listener and then removes it – list should become empty"), // Case 2: listener never added
        Arguments.of(new TestListener("listener-not-added"), false, "Attempts to remove a listener that was never added – list stays empty"), // Case 3: null listener
        Arguments.of(null, false, "Passes null to removeConfigurationEventListener – no exception, list unchanged"));
    }

    /**
     * Verify that a listener added to the context receives configuration events,
     * and after it is removed it no longer receives events.
     */
    @Test
    void removeExistingListenerShouldStopReceivingEvents() {
        // given: a listener is registered
        context.addConfigurationEventListener(mockListener);
        // when: an event is fired
        context.fireConfigurationEvent(mockEvent);
        // then: the listener receives the event exactly once
        verify(mockListener, times(1)).listen(mockEvent);
        // reset interactions to isolate the next phase
        clearInvocations(mockListener);
        // when: the listener is removed and another event is fired
        context.removeConfigurationEventListener(mockListener);
        context.fireConfigurationEvent(mockEvent);
        // then: the listener should not be invoked any more
        verifyNoInteractions(mockListener);
    }

    /**
     * Removing a listener that was never added must not throw and must have no effect.
     */
    @Test
    void removeNonExistingListenerShouldBeNoOp() {
        // given: a listener that has never been added
        // when: we attempt to remove it
        Assertions.assertDoesNotThrow(() -> context.removeConfigurationEventListener(mockListener));
        // and: fire an event
        context.fireConfigurationEvent(mockEvent);
        // then: the listener must not have been called
        verifyNoInteractions(mockListener);
    }

    /**
     * Parameterized test that covers the three JSON‑specified scenarios:
     * <ol>
     *   <li>Remove a listener that was added – the internal list should become empty.</li>
     *   <li>Remove a listener that was never added – the list stays unchanged (empty).</li>
     *   <li>Remove {@code null} – no exception and the list stays unchanged.</li>
     * </ol>
     *
     * The test accesses the private {@code configurationEventListenerList} via reflection
     * to assert its size and that it does not contain the removed listener.
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("removeListenerProvider")
    void removeConfigurationEventListener_behaviour(TestListener listener, boolean shouldAddFirst, String description) throws Exception {
        // Arrange: optionally add the listener before removal
        if (shouldAddFirst && listener != null) {
            context.addConfigurationEventListener(listener);
        }
        // Act: attempt removal (null is allowed)
        assertDoesNotThrow(() -> context.removeConfigurationEventListener(listener));
        // Assert: inspect the internal list via reflection
        Field listField = ContextBase.class.getDeclaredField("configurationEventListenerList");
        listField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<ConfigurationEventListener> internalList = (List<ConfigurationEventListener>) listField.get(context);
        // The list must never be null
        assertNotNull(internalList, "Internal listener list should not be null");
        // After removal the list size must be 0 (all three scenarios start with an empty list)
        assertEquals(0, internalList.size(), "After removal the internal listener list should be empty");
        // If a non‑null listener was supplied, ensure it is not present in the list
        if (listener != null) {
            assertFalse(internalList.contains(listener), "The removed listener must not be present in the internal list");
        }
    }
}
