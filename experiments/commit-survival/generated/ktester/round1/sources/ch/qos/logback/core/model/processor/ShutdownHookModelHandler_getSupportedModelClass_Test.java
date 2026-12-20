package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.ShutdownHookModel;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Method;

@ExtendWith(MockitoExtension.class)
class ShutdownHookModelHandler_getSupportedModelClass_Test {

    @Mock
    Context // mock of the required Context dependency
    mockContext;

    // instance under test
    private ShutdownHookModelHandler handler;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh handler for each test, using the mocked Context
        handler = new ShutdownHookModelHandler(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the reference – not strictly required but keeps the test tidy
        handler = null;
    }

    @Test
    void getSupportedModelClass_returnsShutdownHookModelClass() {
        // GIVEN – the handler is already instantiated in @BeforeEach
        // WHEN
        Class<ShutdownHookModel> result = handler.getSupportedModelClass();
        // THEN
        assertEquals(ShutdownHookModel.class, result, "getSupportedModelClass() should return ShutdownHookModel.class");
    }

    /**
     * Direct invocation of the protected method via the public subclass.
     * Verifies that the returned Class object is exactly {@link ShutdownHookModel}.class.
     */
    @Test
    void getSupportedModelClass_returnsShutdownHookModelClass_directInvocation() {
        // WHEN
        Class<ShutdownHookModel> result = handler.getSupportedModelClass();
        // THEN
        assertEquals(ShutdownHookModel.class, result, "getSupportedModelClass() should return ShutdownHookModel.class");
    }

    /**
     * Invocation of the protected method using Java reflection.
     * Ensures that even when accessed reflectively the method returns the correct class literal.
     */
    @Test
    void getSupportedModelClass_returnsShutdownHookModelClass_reflection() throws Exception {
        // GIVEN: obtain the protected method via reflection
        Method method = ShutdownHookModelHandler.class.getDeclaredMethod("getSupportedModelClass");
        // make the protected method accessible
        method.setAccessible(true);
        // WHEN: invoke the method on the handler instance
        @SuppressWarnings("unchecked")
        Class<ShutdownHookModel> result = (Class<ShutdownHookModel>) method.invoke(handler);
        // THEN: the result must be the exact ShutdownHookModel class literal
        assertEquals(ShutdownHookModel.class, result, "Reflective invocation of getSupportedModelClass() should return ShutdownHookModel.class");
    }
}
