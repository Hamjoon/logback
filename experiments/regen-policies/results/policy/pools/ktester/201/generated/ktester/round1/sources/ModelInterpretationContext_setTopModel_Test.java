package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ModelInterpretationContext_setTopModel_Test {

    @Mock
    Context // Mocked Context required by the constructor
    mockContext;

    // Instance under test
    ModelInterpretationContext mic;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh ModelInterpretationContext before each test
        mic = new ModelInterpretationContext(mockContext);
    }

    /**
     * Supplies the argument sets for {@link #setTopModelSequence_ReturnsExpectedTopModel}.
     *
     * @return a stream of {@link Arguments} where each argument consists of a list of
     *         models to assign (in order) and the model expected to be returned
     *         by {@code getTopModel} after the last assignment.
     */
    static Stream<Arguments> provideTopModelSequences() {
        Model modelA = new Model() {
        };
        Model modelB = new Model() {
        };
        // 1. Only null assignment
        List<Model> onlyNull = new ArrayList<>();
        onlyNull.add(null);
        // 2. Single non‑null assignment
        List<Model> single = new ArrayList<>();
        single.add(modelA);
        // 3. Two different assignments (modelA then modelB)
        List<Model> overwrite = new ArrayList<>();
        overwrite.add(modelA);
        overwrite.add(modelB);
        return Stream.of(Arguments.of(onlyNull, null), Arguments.of(single, modelA), Arguments.of(overwrite, modelB));
    }

    @Test
    void topModelIsNullBeforeSetting() {
        assertNull(mic.getTopModel(), "Top model should be null before setTopModel is invoked");
    }

    @Test
    void setTopModelAssignsModel() {
        // Given
        Model model = new Model() {
        };
        // When
        mic.setTopModel(model);
        // Then
        assertEquals(model, mic.getTopModel(), "getTopModel should return the model that was set via setTopModel");
    }

    @Test
    void setTopModelReplacesExistingModel() {
        // Given first model
        Model firstModel = new Model() {
        };
        mic.setTopModel(firstModel);
        assertEquals(firstModel, mic.getTopModel(), "Initial model should be stored correctly");
        // And a second model
        Model secondModel = new Model() {
        };
        // When
        mic.setTopModel(secondModel);
        // Then
        assertEquals(secondModel, mic.getTopModel(), "setTopModel should replace the previously stored model");
        assertNotEquals(firstModel, mic.getTopModel(), "The previous model reference should no longer be returned");
    }

    /**
     * Executes a sequence of {@code setTopModel} calls and verifies that the
     * final value returned by {@code getTopModel} matches the expected model.
     *
     * The data provider supplies:
     * <ul>
     *   <li>Setting {@code null} only → expected {@code null}
     *   <li>Setting a single non‑null model → expected that same model
     *   <li>Setting two different models → expected the second model
     * </ul>
     */
    @ParameterizedTest(name = "{index} => assignments={0}, expected={1}")
    @MethodSource("provideTopModelSequences")
    void setTopModelSequence_ReturnsExpectedTopModel(List<Model> assignments, Model expected) {
        // Apply each assignment in the order supplied
        for (Model m : assignments) {
            mic.setTopModel(m);
        }
        // Verify that the getter reflects the last assignment (or null)
        assertEquals(expected, mic.getTopModel(), "After the sequence of setTopModel calls, getTopModel should return the expected model");
    }

    @Test
    void setTopModelIdempotentAssignment_ReturnsSameInstance() {
        // Given a single model instance
        Model modelX = new Model() {
        };
        // When the same instance is assigned twice
        mic.setTopModel(modelX);
        mic.setTopModel(modelX);
        // Then the getter must still return the exact same instance
        assertSame(modelX, mic.getTopModel(), "Assigning the same Model instance twice should leave the stored reference unchanged");
    }
}
