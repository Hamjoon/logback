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

    /**
     * Mocked Context required by the constructor of {@link DefineModelHandler}.
     */
    @Mock
    Context mockContext;

    /**
     * Instance under test.
     */
    DefineModelHandler handler;

    @BeforeEach
    void setupBeforeEach() {
        // The handler only needs a Context; the mock is sufficient.
        handler = new DefineModelHandler(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release references for GC – not strictly required but keeps the pattern clear.
        handler = null;
    }

    @Test
    @DisplayName("getSupportedModelClass() should return DefineModel.class")
    void getSupportedModelClass_returnsDefineModelClass() {
        // GIVEN – handler is already instantiated in @BeforeEach
        // WHEN
        Class<DefineModel> result = handler.getSupportedModelClass();
        // THEN
        assertNotNull(result, "The returned class should not be null");
        assertEquals(DefineModel.class, result, "DefineModelHandler must report DefineModel as the supported model class");
    }
}
