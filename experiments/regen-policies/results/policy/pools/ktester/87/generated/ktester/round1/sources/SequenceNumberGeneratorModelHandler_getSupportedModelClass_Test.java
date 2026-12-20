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
    Context // mocked dependency for the handler
    mockContext;

    SequenceNumberGeneratorModelHandler handler;

    @BeforeEach
    void setupBeforeEach() {
        // The handler only needs a Context; we provide the mocked one.
        handler = new SequenceNumberGeneratorModelHandler(mockContext);
        // The real handler expects a Context; we provide the mocked one.
        handler = new SequenceNumberGeneratorModelHandler(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release references to aid garbage collection.
        handler = null;
        handler = null;
    }

    @Test
    void getSupportedModelClass_returnsSequenceNumberGeneratorModelClass() {
        // Given: a freshly constructed handler (setup in @BeforeEach)
        // When: invoking the method under test
        Class<SequenceNumberGeneratorModel> result = handler.getSupportedModelClass();
        // Then: it should return the exact class object for SequenceNumberGeneratorModel
        assertEquals(SequenceNumberGeneratorModel.class, result, "getSupportedModelClass should return SequenceNumberGeneratorModel.class");
    }

    /**
     * Test case 1 – verify that the method returns the exact
     * {@link SequenceNumberGeneratorModel} class object.
     */
    @Test
    void getSupportedModelClass_returnsExactClassObject() {
        // When
        Class<SequenceNumberGeneratorModel> result = handler.getSupportedModelClass();
        // Then
        assertEquals(SequenceNumberGeneratorModel.class, result, "getSupportedModelClass should return SequenceNumberGeneratorModel.class");
    }

    /**
     * Test case 2 – confirm that the returned class is assignable to {@link Model}.
     */
    @Test
    void getSupportedModelClass_isAssignableToModel() {
        // When
        Class<?> result = handler.getSupportedModelClass();
        // Then
        assertTrue(Model.class.isAssignableFrom(result), "The class returned by getSupportedModelClass() must extend Model");
    }

    /**
     * Test case 3 – ensure that repeated calls return the same {@code Class}
     * instance (identity equality).
     */
    @Test
    void getSupportedModelClass_returnsSameInstanceOnRepeatedCalls() {
        // When
        Class<?> firstCall = handler.getSupportedModelClass();
        Class<?> secondCall = handler.getSupportedModelClass();
        // Then
        assertSame(firstCall, secondCall, "Repeated invocations should return the identical Class instance");
    }

    /**
     * Test case 4 – when the method is accessed via a subclass (anonymous inner
     * class) of {@link SequenceNumberGeneratorModelHandler}, it still returns
     * {@link SequenceNumberGeneratorModel}.class.
     */
    @Test
    void getSupportedModelClass_fromAnonymousSubclass_returnsExactClass() {
        // Given: an anonymous subclass of the handler
        SequenceNumberGeneratorModelHandler subclassHandler = new SequenceNumberGeneratorModelHandler(mockContext) {
        };
        // When
        Class<?> result = subclassHandler.getSupportedModelClass();
        // Then
        assertEquals(SequenceNumberGeneratorModel.class, result, "Even from a subclass, getSupportedModelClass() must return SequenceNumberGeneratorModel.class");
    }
}
