package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.DefineModel;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class DefineModelHandler_getSupportedModelClass_Test {

    @Mock
    Context // mocked Context – no real behavior required
    mockContext;

    private TestableDefineModelHandler handler;

    /**
     * A concrete subclass that makes the protected method visible for testing.
     */
    private static class TestableDefineModelHandler extends DefineModelHandler {

        TestableDefineModelHandler(Context context) {
            super(context);
        }

        /**
         * Exposes the protected {@code getSupportedModelClass()} for the test.
         */
        Class<DefineModel> exposeGetSupportedModelClass() {
            return super.getSupportedModelClass();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh handler instance before each test.
        handler = new TestableDefineModelHandler(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up the instance reference.
        handler = null;
    }

    @Test
    void getSupportedModelClass_returnsDefineModelClass() {
        // GIVEN – a handler instance (already created in @BeforeEach)
        // WHEN
        Class<DefineModel> result = handler.exposeGetSupportedModelClass();
        // THEN
        assertNotNull(result, "The returned class should not be null");
        assertEquals(DefineModel.class, result, "DefineModelHandler#getSupportedModelClass() must return DefineModel.class");
    }
}
