package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.conditional.ElseModel;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.IfModel;

@ExtendWith(MockitoExtension.class)
class ElseModelHandler_getSupportedModelClass_Test {

    // Mocked dependency required by ElseModelHandler
    @Mock
    Context mockContext;

    // Instance under test
    ElseModelHandler handler;

    @BeforeEach
    void setupBeforeEach() {
        // The constructor only forwards the context to the superclass,
        // so a simple mock is sufficient.
        handler = new ElseModelHandler(mockContext);
    }

    @Test
    void getSupportedModelClass_returnsElseModelClass() {
        // When
        Class<ElseModel> result = handler.getSupportedModelClass();
        // Then
        assertEquals(ElseModel.class, result, "ElseModelHandler should support ElseModel class");
    }

    /**
     * Ensure the method never returns {@code null}.
     */
    @Test
    void getSupportedModelClass_nonNull() {
        // When
        Class<?> result = handler.getSupportedModelClass();
        // Then
        assertNotNull(result, "The returned Class object must not be null");
    }

    /**
     * Verify that the returned class implements/extends the base {@link Model} interface.
     */
    @Test
    void getSupportedModelClass_assignableToModel() {
        // When
        Class<?> result = handler.getSupportedModelClass();
        // Then
        assertTrue(Model.class.isAssignableFrom(result), "ElseModel class should be assignable to Model");
    }

    /**
     * The method should be stateless – different handler instances must return the
     * same {@code Class} object.
     */
    @Test
    void getSupportedModelClass_consistencyAcrossInstances() {
        // Given two independent handler instances
        ElseModelHandler handlerA = new ElseModelHandler(mockContext);
        ElseModelHandler handlerB = new ElseModelHandler(mockContext);
        // When
        Class<?> classA = handlerA.getSupportedModelClass();
        Class<?> classB = handlerB.getSupportedModelClass();
        // Then
        assertSame(classA, classB, "All ElseModelHandler instances should return the identical Class object");
    }

    /**
     * Negative checks – the returned class must not be some other model type.
     */
    @Test
    void getSupportedModelClass_notOtherModel() {
        // When
        Class<?> result = handler.getSupportedModelClass();
        // Then
        assertNotEquals(IfModel.class, result, "Returned class must not be IfModel.class");
        assertNotEquals(Object.class, result, "Returned class must not default to Object.class");
    }

    /**
     * Verify the fully‑qualified name of the returned class.
     */
    @Test
    void getSupportedModelClass_fullyQualifiedName() {
        // When
        Class<?> result = handler.getSupportedModelClass();
        // Then
        assertEquals("ch.qos.logback.core.model.conditional.ElseModel", result.getName(), "The fully qualified name of the supported class is incorrect");
    }
}
