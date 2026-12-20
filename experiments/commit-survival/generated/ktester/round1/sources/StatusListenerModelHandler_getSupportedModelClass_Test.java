package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.StatusListenerModel;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class StatusListenerModelHandler_getSupportedModelClass_Test {

    @Mock
    Context // mock of the required Context dependency
    mockContext;

    // instance under test
    private StatusListenerModelHandler handler;

    /**
     * Executed before each test method.
     * Creates a fresh instance of the class under test using the mocked Context.
     */
    @BeforeEach
    void setupBeforeEach() {
        // The handler's constructor is expected to accept a Context argument.
        // If the real implementation changes, adjust this instantiation accordingly.
        handler = new StatusListenerModelHandler(mockContext);
    }

    /**
     * Executed after each test method.
     * Resets the handler reference to aid garbage collection and ensure test isolation.
     */
    @AfterEach
    void teardownAfterEach() {
        handler = null;
    }

    /**
     * Verifies that {@code getSupportedModelClass()} returns the exact
     * {@link StatusListenerModel} class object.
     */
    @Test
    void getSupportedModelClass_returnsStatusListenerModelClass() {
        // When: call the method under test
        Class<StatusListenerModel> result = handler.getSupportedModelClass();
        // Then: the result must be the exact StatusListenerModel class object
        assertEquals(StatusListenerModel.class, result, "The handler should support StatusListenerModel.class");
    }
}
