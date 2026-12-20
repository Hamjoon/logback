package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.model.Model;

@ExtendWith(MockitoExtension.class)
class SequenceNumberGeneratorModelHandler_getSupportedModelClass_Test {

    @Mock
    Context // mocked dependency for the handler constructor
    mockContext;

    SequenceNumberGeneratorModelHandler handler;

    @BeforeEach
    void setupBeforeEach() {
        // The mock Context is injected by MockitoExtension (@Mock annotation)
        // Create a fresh instance of the class under test before each test
        handler = new SequenceNumberGeneratorModelHandler(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up references to help GC and avoid accidental reuse
        handler = null;
    }

    @Test
    void getSupportedModelClass_shouldReturnSequenceNumberGeneratorModelClass() {
        // given – the handler is already instantiated in @BeforeEach
        // when
        Class<SequenceNumberGeneratorModel> result = handler.getSupportedModelClass();
        // then
        assertEquals(SequenceNumberGeneratorModel.class, result, "getSupportedModelClass() must return SequenceNumberGeneratorModel.class");
        assertNotNull(result, "Returned Class must never be null");
        assertTrue(SequenceNumberGeneratorModel.class.isAssignableFrom(result), "Returned Class should be assignable to SequenceNumberGeneratorModel");
    }

    /* -------------------------------------------------------------
     * Group: getSupportedModelClass_determinism
     * ------------------------------------------------------------- */
    @Test
    void getSupportedModelClass_determinism_sameReferenceOnRepeatedCalls() {
        // when – call the method twice on the same instance
        Class<?> firstCall = handler.getSupportedModelClass();
        Class<?> secondCall = handler.getSupportedModelClass();
        // then – the two references must be identical (==)
        assertSame(firstCall, secondCall, "Repeated calls on the same instance should return the identical Class object");
    }

    /* -------------------------------------------------------------
     * Group: getSupportedModelClass_multipleInstances
     * ------------------------------------------------------------- */
    @Test
    void getSupportedModelClass_multipleInstances_sameReferenceAcrossInstances() {
        // given – two independent handler instances
        SequenceNumberGeneratorModelHandler handler2 = new SequenceNumberGeneratorModelHandler(mockContext);
        // when – retrieve the supported class from each handler
        Class<?> classFromFirst = handler.getSupportedModelClass();
        Class<?> classFromSecond = handler2.getSupportedModelClass();
        // then – both references must be identical (==)
        assertSame(classFromFirst, classFromSecond, "Different handler instances must return the same Class reference");
    }

    /* -------------------------------------------------------------
     * Group: getSupportedModelClass_fullyQualifiedName
     * ------------------------------------------------------------- */
    @Test
    void getSupportedModelClass_fullyQualifiedName_isCorrect() {
        // when
        Class<?> result = handler.getSupportedModelClass();
        // then – verify the fully‑qualified name matches the specification
        assertEquals("ch.qos.logback.core.model.SequenceNumberGeneratorModel", result.getName(), "The Class object should have the fully‑qualified name " + "\"ch.qos.logback.core.model.SequenceNumberGeneratorModel\"");
    }

    /* -------------------------------------------------------------
     * Group: getSupportedModelClass_assignableToModelInterface
     * ------------------------------------------------------------- */
    @Test
    void getSupportedModelClass_assignableToModelInterface() {
        // when
        Class<?> result = handler.getSupportedModelClass();
        // then – the returned class must be assignable to the generic Model interface
        assertTrue(Model.class.isAssignableFrom(result), "The returned Class must be assignable to ch.qos.logback.core.model.Model");
    }

    /* -------------------------------------------------------------
     * Group: getSupportedModelClass_isConcreteClass
     * ------------------------------------------------------------- */
    @Test
    void getSupportedModelClass_isConcreteClass() {
        // when
        Class<?> result = handler.getSupportedModelClass();
        // then – ensure the class is concrete (not abstract, not an interface)
        assertFalse(result.isInterface(), "The returned Class must not be an interface");
        assertFalse(java.lang.reflect.Modifier.isAbstract(result.getModifiers()), "The returned Class must not be abstract (it should be a concrete class)");
    }
}
