package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.InsertFromJNDIModel;
import org.junit.jupiter.api.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class InsertFromJNDIModelHandler_getSupportedModelClass_Test {

    @Mock
    Context // mocked dependency for the handler constructor
    mockContext;

    private InsertFromJNDIModelHandler handler;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh handler instance before each test.
        handler = new InsertFromJNDIModelHandler(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help garbage collection and avoid accidental reuse.
        handler = null;
    }

    @Test
    void getSupportedModelClass_returnsInsertFromJNDIModelClass() {
        // When: invoke the method under test
        Class<InsertFromJNDIModel> result = handler.getSupportedModelClass();
        // Then: the result must be non‑null and equal to InsertFromJNDIModel.class
        assertNotNull(result, "The returned class should not be null");
        assertEquals(InsertFromJNDIModel.class, result, "getSupportedModelClass() must return InsertFromJNDIModel.class");
    }
}