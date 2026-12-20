package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ModelInterpretationContext_getTopModel_Test {

    @Mock
    Context // Mockito will provide a mock Context instance
    mockContext;

    ModelInterpretationContext mic;

    /**
     * Simple concrete implementation of {@link Model} with a mutable integer field.
     * This class is only used inside the test suite; it does not aim to replicate
     * the full behaviour of Logback's Model hierarchy.
     */
    static class TestModel extends Model {

        private int value;

        public int getValue() {
            return value;
        }

        public void setValue(int value) {
            this.value = value;
        }
    }

    /**
     * Subclass of {@link TestModel} to verify that type information is preserved.
     */
    static class SubModel extends TestModel {
        // No additional behaviour needed for the test.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh ModelInterpretationContext for each test
        mic = new ModelInterpretationContext(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern consistent
        mic = null;
    }

    @Test
    void getTopModel_returnsNullWhenNotSet() {
        // Given: a newly created ModelInterpretationContext (setUp does this)
        // When
        Model result = mic.getTopModel();
        // Then
        assertNull(result, "Top model should be null before any value is set");
    }

    @Test
    void getTopModel_returnsModelAfterSetTopModel() {
        // Set a mock Model and verify that the same instance is returned.
        Model mockModel = mock(Model.class);
        mic.setTopModel(mockModel);
        assertSame(mockModel, mic.getTopModel(), "getTopModel should return the model that was set via setTopModel");
    }

    @Test
    void copyConstructor_doesNotCopyTopModel() {
        // Given: original context with a top model set
        Model originalModel = mock(Model.class);
        mic.setTopModel(originalModel);
        // When: creating a copy via the copy‑constructor
        ModelInterpretationContext copy = new ModelInterpretationContext(mic);
        // Then: the copy's top model should be null (it is not copied by the constructor)
        assertNull(copy.getTopModel(), "The copy constructor should not copy the topModel field; it must be null in the new instance");
        // Also verify that the original still holds its top model
        assertSame(originalModel, mic.getTopModel(), "Original instance should still retain its top model");
    }

    @Test
    void getTopModel_returnsNullAfterExplicitNullSet() {
        // Explicitly set null and verify that getTopModel() reflects it.
        mic.setTopModel(null);
        assertNull(mic.getTopModel(), "After calling setTopModel(null), getTopModel should return null");
    }

    @Test
    void getTopModel_returnsReferenceNotCopy_mutableStateObserved() {
        // Use a concrete mutable Model implementation to prove reference semantics.
        TestModel mutableModel = new TestModel();
        mutableModel.setValue(42);
        mic.setTopModel(mutableModel);
        // Mutate the model after it has been stored.
        mutableModel.setValue(99);
        // The change must be visible through getTopModel().
        Model result = mic.getTopModel();
        assertNotNull(result, "Result should not be null");
        assertTrue(result instanceof TestModel, "Result should be an instance of TestModel");
        assertEquals(99, ((TestModel) result).getValue(), "Mutating the stored model should be observable via getTopModel()");
    }

    @Test
    void getTopModel_multipleSetTopModel_calls_lastAssignmentWins() {
        // First assignment.
        Model modelA = mock(Model.class);
        mic.setTopModel(modelA);
        // Second assignment overwrites the first.
        Model modelB = mock(Model.class);
        mic.setTopModel(modelB);
        assertSame(modelB, mic.getTopModel(), "The last call to setTopModel should determine the value returned by getTopModel");
    }

    @Test
    void getTopModel_setNonNullThenNull_returnsNull() {
        // Set a non‑null model first.
        Model modelA = mock(Model.class);
        mic.setTopModel(modelA);
        // Overwrite with null.
        mic.setTopModel(null);
        assertNull(mic.getTopModel(), "An explicit null assignment should overwrite any previous non‑null top model");
    }

    @Test
    void getTopModel_preservesSubclassInstance() {
        // Use a custom subclass of Model.
        SubModel subModel = new SubModel();
        mic.setTopModel(subModel);
        Model result = mic.getTopModel();
        assertSame(subModel, result, "The exact subclass instance set via setTopModel must be returned");
        assertTrue(result instanceof SubModel, "Returned model should retain its subclass type (SubModel)");
    }
}
