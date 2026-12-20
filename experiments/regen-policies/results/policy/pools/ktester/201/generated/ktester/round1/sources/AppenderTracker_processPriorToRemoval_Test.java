package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AppenderTracker_processPriorToRemoval_Test {

    // ---------------------------------------------------------------------
    @Mock
    Context mockContext;

    @Mock
    AppenderFactory<Object> mockFactory;

    @Mock
    Appender<Object> mockAppender;

    TestableAppenderTracker<Object> tracker;

    /**
     * Minimal concrete implementation of {@link AppenderTracker} that
     * exposes {@code processPriorToRemoval} via a public method.
     */
    private static class TestableAppenderTracker<E> extends AppenderTracker<E> {

        TestableAppenderTracker(Context context, AppenderFactory<E> appenderFactory) {
            super(context, appenderFactory);
        }

        /**
         * Public wrapper used by the test to invoke the protected method.
         */
        void invokeProcessPriorToRemoval(Appender<E> component) {
            super.processPriorToRemoval(component);
        }

        // The abstract methods are not relevant for this test; simple stubs suffice.
        @Override
        protected Appender<E> buildComponent(String key) {
            return null;
        }

        @Override
        protected boolean isComponentStale(Appender<E> appender) {
            return false;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Instantiate a concrete tracker that only needs to implement the abstract
        // methods of AppenderTracker. The concrete class is defined at the bottom
        // of this file.
        tracker = new TestableAppenderTracker<>(mockContext, mockFactory);
    }

    @Test
    void processPriorToRemovalShouldStopAppender() {
        // When
        tracker.invokeProcessPriorToRemoval(mockAppender);
        // Then
        verify(mockAppender, times(1)).stop();
    }

    @Test
    void processPriorToRemovalWithNullAppenderShouldThrowNPE() {
        // When / Then
        assertThrows(NullPointerException.class, () -> tracker.invokeProcessPriorToRemoval(null));
    }

    /**
     * Group: processPriorToRemoval_nullComponent
     * <p>
     * Passing a {@code null} appender must result in a {@link NullPointerException}
     * because the implementation blindly calls {@code component.stop()}.
     */
    @Test
    void processPriorToRemoval_nullComponent_ShouldThrowNPE() {
        // When / Then
        assertThrows(NullPointerException.class, () -> tracker.invokeProcessPriorToRemoval(null));
    }

    /**
     * Group: processPriorToRemoval_stopThrowsRuntimeException
     * <p>
     * If the appender's {@code stop()} method throws a runtime exception,
     * {@code processPriorToRemoval} must propagate it unchanged.
     */
    @Test
    void processPriorToRemoval_stopThrowsRuntimeException_ShouldPropagate() {
        // Arrange: make the mock appender throw when stop() is called.
        doThrow(new IllegalStateException("stop failed")).when(mockAppender).stop();
        // When / Then
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> tracker.invokeProcessPriorToRemoval(mockAppender));
        assertEquals("stop failed", thrown.getMessage());
    }
}
