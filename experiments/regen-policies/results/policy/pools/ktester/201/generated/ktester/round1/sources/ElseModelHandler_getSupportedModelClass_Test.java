package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.conditional.ElseModel;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.model.conditional.IfModel;

@ExtendWith(MockitoExtension.class)
class ElseModelHandler_getSupportedModelClass_Test {

    @Mock
    Context // mocked dependency required by the constructor
    mockContext;

    // instance under test
    private ElseModelHandler handler;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance of ElseModelHandler before each test
        handler = new ElseModelHandler(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up the instance reference; Mockito will reset the mock automatically
        handler = null;
    }

    @Test
    void getSupportedModelClass_returnsElseModelClass() {
        // given – the handler is already instantiated in @BeforeEach
        // when
        Class<ElseModel> result = handler.getSupportedModelClass();
        // then
        assertNotNull(result, "Supported model class should not be null");
        assertEquals(ElseModel.class, result, "ElseModelHandler should support ElseModel class");
    }

    @Test
    void getSupportedModelClass_returnsExactElseModelClass() {
        // when
        Class<ElseModel> result = handler.getSupportedModelClass();
        // then
        assertNotNull(result, "Supported model class should not be null");
        assertEquals(ElseModel.class, result, "ElseModelHandler should support ElseModel class");
    }

    @Test
    void getSupportedModelClass_isAssignableToElseModel() {
        // when
        Class<?> result = handler.getSupportedModelClass();
        // then
        assertTrue(ElseModel.class.isAssignableFrom(result), "Returned class must be assignable to ElseModel");
    }

    @Test
    void getSupportedModelClass_isNotAssignableToIfModel() {
        // when
        Class<?> result = handler.getSupportedModelClass();
        // then
        assertFalse(IfModel.class.isAssignableFrom(result), "Returned class must NOT be assignable to IfModel (unrelated class)");
    }
}
