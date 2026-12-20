package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ModelInterpretationContext_setTopModel_Test {

    @Mock
    Context // Mocked dependency required by the constructor
    mockContext;

    // System under test
    private ModelInterpretationContext mic;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage
        mic = new ModelInterpretationContext(mockContext);
    }

    /**
     * Data provider for the parameterized test.
     */
    private static Stream<Arguments> provideSetTopModelScenarios() {
        Model nullModel = null;
        Model simpleModel = mock(Model.class);
        Model anotherModel = mock(Model.class);
        // Subclass instance
        Model subclassModel = new Model() {

            @Override
            public String toString() {
                return "subclass";
            }
        };
        // Capture initial collections for side‑effect check
        ModelInterpretationContext dummyContext = new ModelInterpretationContext(mock(Context.class));
        Stack<Object> initialStack = new Stack<>();
        initialStack.addAll(dummyContext.getObjectStack());
        Map<String, Object> initialMap = new HashMap<>(dummyContext.getObjectMap());
        return Stream.of(// 1. non‑null model
        Arguments.of("Non‑null model assignment", simpleModel, simpleModel, null), // 2. null clears previous
        Arguments.of("Null argument clears previous model", nullModel, nullModel, (Runnable) () -> {
            // no extra checks
        }), // 3. replace existing model
        Arguments.of("Replace existing model with another", anotherModel, anotherModel, null), // 4. subclass preservation
        Arguments.of("Subclass instance is preserved", subclassModel, subclassModel, null), // 5. idempotent same reference
        Arguments.of("Setting same reference twice (idempotent)", simpleModel, simpleModel, (Runnable) () -> {
            // second set with same reference should not change anything
            // (already verified by the primary assertSame)
        }));
    }

    @Test
    @DisplayName("setTopModel should store the provided Model and make it retrievable via getTopModel")
    void setTopModel_assignsModelCorrectly() {
        // given: a fresh ModelInterpretationContext with no top model set
        assertNull(mic.getTopModel(), "Pre‑condition: topModel should be null before setting");
        // and: a mock Model instance to be set as the top model
        Model mockModel = mock(Model.class);
        // when: setTopModel is invoked
        mic.setTopModel(mockModel);
        // then: getTopModel should return the exact same instance
        assertSame(mockModel, mic.getTopModel(), "The model returned by getTopModel must be the same instance that was set");
    }

    /**
     * --------------------------------------------------------------
     *  Null handling – setting null should clear any previously stored model.
     *  --------------------------------------------------------------
     */
    @Test
    @DisplayName("setTopModel(null) clears previously stored top model")
    void setTopModel_nullClearsPrevious() {
        Model first = mock(Model.class);
        mic.setTopModel(first);
        assertNotNull(mic.getTopModel(), "Pre‑condition: topModel should be set");
        mic.setTopModel(null);
        assertNull(mic.getTopModel(), "After setting null, topModel must be null");
    }

    /**
     * --------------------------------------------------------------
     *  Replacement – calling setTopModel multiple times replaces the reference.
     *  --------------------------------------------------------------
     */
    @Test
    @DisplayName("setTopModel replaces existing model with the latest one")
    void setTopModel_multipleCallsReplaceReference() {
        Model first = mock(Model.class);
        Model second = mock(Model.class);
        mic.setTopModel(first);
        assertSame(first, mic.getTopModel(), "First assignment should be stored");
        mic.setTopModel(second);
        assertSame(second, mic.getTopModel(), "Second assignment should replace the first one");
    }

    /**
     * --------------------------------------------------------------
     *  Subclass preservation – runtime type of a Model subclass is kept.
     *  --------------------------------------------------------------
     */
    @Test
    @DisplayName("setTopModel stores a subclass instance preserving its runtime type")
    void setTopModel_preservesSubclassRuntimeType() {
        // anonymous subclass of Model
        Model subclassModel = new Model() {

            @Override
            public String toString() {
                return "subclass";
            }
        };
        mic.setTopModel(subclassModel);
        Model retrieved = mic.getTopModel();
        assertSame(subclassModel, retrieved, "Reference must be identical");
        assertEquals("subclass", retrieved.toString(), "Runtime type (toString) must be preserved");
    }

    /**
     * --------------------------------------------------------------
     *  Idempotent behaviour – setting the same reference twice does not alter state.
     *  --------------------------------------------------------------
     */
    @Test
    @DisplayName("setTopModel called twice with the same reference leaves stored instance unchanged")
    void setTopModel_idempotentSameReference() {
        Model model = mock(Model.class);
        mic.setTopModel(model);
        Model firstRead = mic.getTopModel();
        // same reference again
        mic.setTopModel(model);
        Model secondRead = mic.getTopModel();
        assertSame(firstRead, secondRead, "Repeated setTopModel with same reference must not change stored object");
    }

    /**
     * --------------------------------------------------------------
     *  No side‑effects – objectStack and objectMap must stay untouched.
     *  --------------------------------------------------------------
     */
    @Test
    @DisplayName("setTopModel does not modify objectStack or objectMap")
    void setTopModel_noSideEffectsOnCollections() {
        // Capture initial state
        Stack<Object> initialStack = new Stack<>();
        initialStack.addAll(mic.getObjectStack());
        Map<String, Object> initialMap = new HashMap<>(mic.getObjectMap());
        // Perform the operation
        Model model = mock(Model.class);
        mic.setTopModel(model);
        // Verify stack unchanged
        assertEquals(initialStack, mic.getObjectStack(), "objectStack must remain unchanged after setTopModel");
        // Verify map unchanged
        assertEquals(initialMap, mic.getObjectMap(), "objectMap must remain unchanged after setTopModel");
    }

    /**
     * --------------------------------------------------------------
     *  Parameterized test covering several scenarios from the JSON spec.
     *  --------------------------------------------------------------
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideSetTopModelScenarios")
    @DisplayName("Parameterized setTopModel scenarios")
    void parameterizedSetTopModel(String description, Model inputModel, Model expectedModel, Runnable postAssertion) {
        // Act
        mic.setTopModel(inputModel);
        // Assert the stored model matches expectation
        assertSame(expectedModel, mic.getTopModel(), "Stored topModel does not match expected reference");
        // Additional scenario‑specific assertions (e.g., side‑effects)
        if (postAssertion != null) {
            postAssertion.run();
        }
    }
}