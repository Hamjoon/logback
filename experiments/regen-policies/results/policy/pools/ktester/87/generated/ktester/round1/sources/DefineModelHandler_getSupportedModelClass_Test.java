package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.DefineModel;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.model.Model;

@ExtendWith(MockitoExtension.class)
class DefineModelHandler_getSupportedModelClass_Test {

    @Mock
    Context // mocked dependency required by the constructor
    mockContext;

    // instance under test
    DefineModelHandler handler;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh handler for each test using the mocked Context.
        handler = new DefineModelHandler(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        handler = null;
    }

    @Test
    @DisplayName("getSupportedModelClass() should return DefineModel.class")
    void testGetSupportedModelClassReturnsDefineModelClass() {
        // given – the handler is already instantiated in @BeforeEach
        // when
        Class<DefineModel> result = handler.getSupportedModelClass();
        // then
        assertEquals(DefineModel.class, result, "DefineModelHandler should support DefineModel class");
    }

    @Test
    @DisplayName("getSupportedModelClass() should consistently return the same class")
    void testGetSupportedModelClassIsConsistent() {
        // given – handler is ready
        // when
        Class<DefineModel> firstCall = handler.getSupportedModelClass();
        Class<DefineModel> secondCall = handler.getSupportedModelClass();
        // then
        assertSame(firstCall, secondCall, "Subsequent calls to getSupportedModelClass() should return the same Class object");
    }

    @Test
    @DisplayName("Class returned by getSupportedModelClass() must be assignable to Model")
    void testReturnedClassIsAssignableToModel() {
        // given – handler is instantiated
        // when
        Class<?> returnedClass = handler.getSupportedModelClass();
        // then
        assertTrue(Model.class.isAssignableFrom(returnedClass), "The class returned by getSupportedModelClass() should implement Model");
    }
}
