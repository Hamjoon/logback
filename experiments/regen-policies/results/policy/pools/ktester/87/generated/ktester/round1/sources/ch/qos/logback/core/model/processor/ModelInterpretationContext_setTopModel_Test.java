package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ModelInterpretationContext_setTopModel_Test {

    @Mock
    Context // mocked dependency required by the constructor
    mockContext;

    // object under test
    ModelInterpretationContext mic;

    /**
     * Simple {@link Model} implementation used in the tests.
     */
    static class DummyModel extends Model {

        final String name;

        DummyModel(String name) {
            this.name = name;
        }

        @Override
        public String toString() {
            return "DummyModel{" + "name='" + name + '\'' + '}';
        }
    }

    /**
     * Subclass of {@link DummyModel} to verify that subclasses are accepted.
     */
    static class ExtendedDummyModel extends DummyModel {

        ExtendedDummyModel(String name) {
            super(name);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid cross‑test contamination
        mic = new ModelInterpretationContext(mockContext);
    }

    @Test
    @DisplayName("setTopModel should store the supplied non‑null model")
    void setTopModel_storesNonNullModel() {
        // GIVEN – a mock Model instance
        Model model = org.mockito.Mockito.mock(Model.class);
        // WHEN – the method under test is invoked
        mic.setTopModel(model);
        // THEN – the same instance should be returned by getTopModel()
        assertSame(model, mic.getTopModel(), "The top model returned by getTopModel() must be the same instance that was set");
    }

    @Test
    @DisplayName("setTopModel should accept null and clear the stored top model")
    void setTopModel_acceptsNull() {
        // GIVEN – a previously set model
        Model firstModel = org.mockito.Mockito.mock(Model.class);
        mic.setTopModel(firstModel);
        assertNotNull(mic.getTopModel(), "Pre‑condition: top model should be set");
        // WHEN – setTopModel is called with null
        mic.setTopModel(null);
        // THEN – getTopModel should now return null
        assertNull(mic.getTopModel(), "After setting a null top model, getTopModel() must return null");
    }

    @Test
    @DisplayName("setTopModel does not alter other internal stacks")
    void setTopModel_doesNotAffectStacks() {
        // GIVEN – ensure both stacks are initially empty
        assertTrue(mic.isObjectStackEmpty(), "Object stack must be empty before test");
        assertTrue(mic.isModelStackEmpty(), "Model stack must be empty before test");
        // WHEN – setTopModel is invoked
        Model model = org.mockito.Mockito.mock(Model.class);
        mic.setTopModel(model);
        // THEN – both stacks remain unchanged (still empty)
        assertTrue(mic.isObjectStackEmpty(), "Object stack should remain unchanged after setTopModel");
        assertTrue(mic.isModelStackEmpty(), "Model stack should remain unchanged after setTopModel");
    }

    @Test
    @DisplayName("Basic happy‑path: set a non‑null model and verify getter")
    void setTopModel_basicHappyPath() {
        DummyModel model = new DummyModel("modelA");
        mic.setTopModel(model);
        assertSame(model, mic.getTopModel(), "Getter must return the exact DummyModel instance that was set");
    }

    @Test
    @DisplayName("Edge case: set the top model to null and ensure getter returns null")
    void setTopModel_nullEdgeCase() {
        mic.setTopModel(null);
        assertNull(mic.getTopModel(), "Getter must return null after setTopModel(null)");
    }

    @Test
    @DisplayName("Overwrite scenario: second call overwrites previous topModel")
    void setTopModel_overwriteScenario() {
        DummyModel first = new DummyModel("first");
        DummyModel second = new DummyModel("second");
        mic.setTopModel(first);
        mic.setTopModel(second);
        assertSame(second, mic.getTopModel(), "The last setTopModel call should win and be returned by getTopModel()");
    }

    @Test
    @DisplayName("Idempotent call: same instance supplied twice")
    void setTopModel_idempotentSameInstance() {
        DummyModel duplicate = new DummyModel("duplicate");
        mic.setTopModel(duplicate);
        // second call with the same reference
        mic.setTopModel(duplicate);
        assertSame(duplicate, mic.getTopModel(), "Repeated setting of the same instance must not change the stored reference");
    }

    @Test
    @DisplayName("Subclass handling: accept ExtendedDummyModel without type loss")
    void setTopModel_acceptsSubclass() {
        ExtendedDummyModel subModel = new ExtendedDummyModel("subModel");
        mic.setTopModel(subModel);
        Model retrieved = mic.getTopModel();
        assertSame(subModel, retrieved, "Getter must return the exact subclass instance supplied");
        assertTrue(retrieved instanceof ExtendedDummyModel, "Returned instance should retain its concrete subclass type");
    }

    @Test
    @DisplayName("Isolation from modelStack: setTopModel does not affect stack")
    void setTopModel_isolationFromModelStack() {
        // push a model onto the internal model stack
        DummyModel stacked = new DummyModel("stacked");
        mic.pushModel(stacked);
        assertSame(stacked, mic.peekModel(), "Pre‑condition: peekModel should return the pushed model");
        // now set a different top model
        DummyModel newTop = new DummyModel("newTop");
        mic.setTopModel(newTop);
        // verify stack unchanged
        assertSame(stacked, mic.peekModel(), "After setTopModel, the modelStack must remain unchanged");
        // also verify topModel is the newly set one
        assertSame(newTop, mic.getTopModel(), "Top model field should hold the newly set instance");
    }

    @Test
    @DisplayName("Null‑followed‑by‑non‑null scenario: recover from null")
    void setTopModel_nullFollowedByNonNull() {
        // first call with null – should be safe
        mic.setTopModel(null);
        DummyModel recovered = new DummyModel("recovered");
        // second call with a real model
        mic.setTopModel(recovered);
        assertSame(recovered, mic.getTopModel(), "After a null assignment, a subsequent non‑null setTopModel must store the new model");
    }
}
