package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.mockito.Mockito.mock;

@ExtendWith(MockitoExtension.class)
class ModelInterpretationContext_getTopModel_Test {

    /**
     * Mocked {@link Context} required by the {@link ModelInterpretationContext} constructors.
     */
    @Mock
    Context mockContext;

    /**
     * Instance under test – created fresh for each test method.
     */
    ModelInterpretationContext mic;

    private static class MultipleSetScenario {

        final Model first;

        final Model second;

        final Model expected;

        final String description;

        MultipleSetScenario(Model first, Model second, Model expected, String description) {
            this.first = first;
            this.second = second;
            this.expected = expected;
            this.description = description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    /**
     * Simple concrete subclass of {@link Model} used for the subclass test.
     */
    static class CustomModel extends Model {
        // No additional behaviour needed for the test.
    }

    @BeforeEach
    void setupBeforeEach() {
        // The constructor under test does not depend on any behaviour of the Context,
        // therefore a simple mock is sufficient.
        mic = new ModelInterpretationContext(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        mic = null;
    }

    static Stream<MultipleSetScenario> multipleSetScenarios() {
        Model modelA = mock(Model.class);
        Model modelB = mock(Model.class);
        return Stream.of(new MultipleSetScenario(modelA, modelB, modelB, "Set topModel to modelA, then to a different modelB – last call wins"), new MultipleSetScenario(modelA, modelA, modelA, "Set topModel to modelA twice – the instance stays the same"));
    }

    @Test
    @DisplayName("getTopModel() returns null when no top model has been set")
    void getTopModel_returnsNullByDefault() {
        // When a new ModelInterpretationContext is created, the internal topModel field
        // is never initialised, therefore it should be null.
        assertNull(mic.getTopModel(), "Expected top model to be null before any explicit setTopModel call");
    }

    @Test
    @DisplayName("getTopModel() returns the model previously set via setTopModel")
    void getTopModel_returnsPreviouslySetModel() {
        // Given – a dummy Model instance (can be a mock because Model is an interface/abstract class)
        Model dummyModel = mock(Model.class);
        // When – we set the top model on the context
        mic.setTopModel(dummyModel);
        // Then – getTopModel should return exactly the same instance
        Model retrieved = mic.getTopModel();
        assertNotNull(retrieved, "The retrieved top model should not be null after setting it");
        assertSame(dummyModel, retrieved, "getTopModel() must return the same instance that was supplied to setTopModel()");
    }

    @Test
    @DisplayName("Pushing a Model onto modelStack does not affect topModel (still null)")
    void pushModelDoesNotAffectTopModel_whenTopModelNeverSet() {
        Model dummyStackModel = mock(Model.class);
        mic.pushModel(dummyStackModel);
        // No call to setTopModel – topModel should remain null
        assertNull(mic.getTopModel(), "Top model must stay null even after pushing a model onto the stack");
        // Clean up the stack for good measure
        mic.popModel();
    }

    @Test
    @DisplayName("Top model remains unchanged after stack operations")
    void topModelUnaffectedByStackOperations() {
        // Push a dummy model onto the internal stack
        Model stackModel = mock(Model.class);
        mic.pushModel(stackModel);
        // Set an explicit top model
        Model explicitTop = mock(Model.class);
        mic.setTopModel(explicitTop);
        // Pop the dummy model – this must not change the stored top model
        mic.popModel();
        assertSame(explicitTop, mic.getTopModel(), "Explicit top model must survive stack push/pop operations");
    }

    @Test
    @DisplayName("Setting topModel to null resets the stored value")
    void setTopModel_nullResetsPreviousValue() {
        Model first = mock(Model.class);
        mic.setTopModel(first);
        // Reset to null
        mic.setTopModel(null);
        assertNull(mic.getTopModel(), "After resetting topModel to null, getTopModel() should return null");
    }

    @ParameterizedTest(name = "{index} => {0}")
    @MethodSource("multipleSetScenarios")
    @DisplayName("Multiple setTopModel calls – last call wins")
    void multipleSetTopModel_behaviour(MultipleSetScenario scenario) {
        // first set
        mic.setTopModel(scenario.first);
        // second set (could be same or different)
        mic.setTopModel(scenario.second);
        // verify final state
        assertSame(scenario.expected, mic.getTopModel(), scenario.description);
    }

    @Test
    @DisplayName("Top model can be a subclass of Model")
    void topModelCanBeSubclassInstance() {
        CustomModel subModel = new CustomModel();
        mic.setTopModel(subModel);
        Model retrieved = mic.getTopModel();
        assertSame(subModel, retrieved, "getTopModel() must return the exact subclass instance that was set");
        assertTrue(retrieved instanceof CustomModel, "Returned model should be an instance of CustomModel");
    }

    @Test
    @DisplayName("Resetting to null then setting a new model works")
    void resetToNullThenSetAgain() {
        Model modelA = mock(Model.class);
        Model modelB = mock(Model.class);
        mic.setTopModel(modelA);
        // reset
        mic.setTopModel(null);
        // set again
        mic.setTopModel(modelB);
        assertSame(modelB, mic.getTopModel(), "After resetting to null and setting a new model, getTopModel() must return the new model");
    }

    @Test
    @DisplayName("Multiple successive getTopModel() calls return the same instance")
    void getTopModel_idempotentCalls() {
        Model modelC = mock(Model.class);
        mic.setTopModel(modelC);
        // Call getTopModel several times and verify identity each time
        for (int i = 0; i < 5; i++) {
            Model retrieved = mic.getTopModel();
            assertSame(modelC, retrieved, "Call #" + (i + 1) + " of getTopModel() should return the original instance");
        }
    }
}
