package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.conditional.ElseModel;
import org.junit.jupiter.api.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.model.Model;
import java.lang.reflect.Method;
import org.junit.jupiter.api.extension.ExtendWith;
import ch.qos.logback.core.model.processor.ModelHandlerBase;

@ExtendWith(MockitoExtension.class)
class ElseModelHandler_getSupportedModelClass_Test {

    @Mock
    Context // mocked Context supplied to the handler
    mockContext;

    // instance under test
    ElseModelHandler handler;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh handler for each test using the mocked Context
        handler = new ElseModelHandler(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required
        handler = null;
    }

    @Test
    void getSupportedModelClass_returnsElseModelClass() {
        // Given: an ElseModelHandler instance (already created in @BeforeEach)
        // When: we invoke the protected method getSupportedModelClass()
        // (protected is accessible because this test resides in the same package)
        Class<ElseModel> result = handler.getSupportedModelClass();
        // Then: the returned class should be ElseModel.class
        assertNotNull(result, "The returned class should not be null");
        assertEquals(ElseModel.class, result, "ElseModelHandler should support ElseModel.class");
    }

    /* --------------------------------------------------------------------- *
     *  Direct invocation on the concrete handler (group: getSupportedModelClass_direct)
     * --------------------------------------------------------------------- */
    @Test
    void getSupportedModelClass_direct_returnsElseModelClass() {
        // When: we invoke the protected method directly (test class is in the same package)
        Class<ElseModel> result = handler.getSupportedModelClass();
        // Then: the returned class must be ElseModel.class and non‑null
        assertNotNull(result, "The returned class should not be null");
        assertEquals(ElseModel.class, result, "ElseModelHandler should support ElseModel.class");
    }

    /* --------------------------------------------------------------------- *
     *  Invocation via a reference of the superclass type (group: getSupportedModelClass_viaBaseReference)
     * --------------------------------------------------------------------- */
    @Test
    void getSupportedModelClass_viaBaseReference_returnsElseModelClass()throws Exception {
        // Given: a reference of type ModelHandlerBase pointing to the same instance
        ModelHandlerBase baseRef = handler;
        // When: we call the protected method through the base reference using reflection
        Method method = ModelHandlerBase.class.getDeclaredMethod("getSupportedModelClass");
        method.setAccessible(true);
        Class<?> result = (Class<?>) method.invoke(baseRef);
        // Then: it must resolve to ElseModel.class
        assertNotNull(result, "Result should not be null when called via base reference");
        assertEquals(ElseModel.class, result, "Even when referenced as ModelHandlerBase, ElseModelHandler must return ElseModel.class");
    }

    /* --------------------------------------------------------------------- *
     *  Reflection based invocation (group: getSupportedModelClass_reflection)
     * --------------------------------------------------------------------- */
    @Test
    void getSupportedModelClass_reflection_invokesSuccessfully() throws Exception {
        // Obtain the Method object for the protected method
        Method method = ElseModelHandler.class.getDeclaredMethod("getSupportedModelClass");
        // Ensure we can access it
        method.setAccessible(true);
        // Invoke the method on the handler instance
        Object invokeResult = method.invoke(handler);
        // Verify the result is the expected class and that no exception was thrown
        assertNotNull(invokeResult, "Reflection invocation should return a non‑null Class object");
        assertTrue(invokeResult instanceof Class, "Returned object must be a Class instance");
        assertEquals(ElseModel.class, invokeResult, "Reflection should yield ElseModel.class");
    }

    /* --------------------------------------------------------------------- *
     *  Assignability check (group: getSupportedModelClass_assignability)
     * --------------------------------------------------------------------- */
    @Test
    void getSupportedModelClass_assignableToModelInterface() {
        // When: we retrieve the supported class
        Class<?> supported = handler.getSupportedModelClass();
        // Then: it must be assignable to the Model interface (ElseModel implements Model)
        assertTrue(Model.class.isAssignableFrom(supported), "The class returned by getSupportedModelClass() must be assignable to Model");
    }
}