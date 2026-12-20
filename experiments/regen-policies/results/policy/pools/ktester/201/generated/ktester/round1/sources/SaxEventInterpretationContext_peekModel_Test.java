package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.Stack;
import java.util.stream.Stream;
import static org.mockito.Mockito.mock;

@ExtendWith(MockitoExtension.class)
class SaxEventInterpretationContext_peekModel_Test {

    // Mocks for the dependencies required by the constructor
    @Mock
    Context mockContext;

    @Mock
    SaxEventInterpreter mockInterpreter;

    // Instance under test
    SaxEventInterpretationContext interpretationContext;

    @BeforeEach
    void setupBeforeEach() {
        // The real constructor expects a Context and a SaxEventInterpreter.
        // The test only cares about the model stack behaviour, so we can safely
        // pass the mocked collaborators.
        interpretationContext = new SaxEventInterpretationContext(mockContext, mockInterpreter);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse
        interpretationContext = null;
    }

    /**
     * Provides test data for {@link #peekModel_variousScenarios(Object[])}.
     *
     * Each argument array contains:
     * <ul>
     *   <li>a description (String) – used only for readability,
     *   <li>the number of models to push onto the stack (int),
     *   <li>the expected model instance that should be returned by {@code peekModel()}.
     * </ul>
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> peekModelScenarios() {
        Model modelA = mock(Model.class);
        Model modelB = mock(Model.class);
        return Stream.of(// description, numberOfPushes, expectedModel
        org.junit.jupiter.params.provider.Arguments.of("single element", 1, modelA, new Model[] { modelA }), org.junit.jupiter.params.provider.Arguments.of("multiple elements", 2, modelB, new Model[] { modelA, modelB }));
    }

    @Test
    void peekModel_returnsNull_whenStackIsEmpty() {
        // Given: a newly created context (its modelStack is empty)
        // When
        Model result = interpretationContext.peekModel();
        // Then
        assertNull(result, "peekModel() should return null when the model stack is empty");
    }

    @Test
    void peekModel_returnsTopModel_withoutRemoving_it_whenStackHasElements() {
        // Given
        Model firstModel = org.mockito.Mockito.mock(Model.class);
        Model secondModel = org.mockito.Mockito.mock(Model.class);
        interpretationContext.pushModel(firstModel);
        // this should be on top
        interpretationContext.pushModel(secondModel);
        // When
        Model peeked = interpretationContext.peekModel();
        // Then
        assertNotNull(peeked, "peekModel() should not return null when the stack is not empty");
        assertSame(secondModel, peeked, "peekModel() should return the model that was last pushed");
        // Ensure the stack was not altered by peekModel()
        Model afterPeek = interpretationContext.popModel();
        assertSame(secondModel, afterPeek, "popModel() should still return the top element that was peeked");
        Model remaining = interpretationContext.popModel();
        assertSame(firstModel, remaining, "The next element should be the one that was pushed first");
        assertTrue(interpretationContext.isModelStackEmpty(), "The model stack should be empty after popping both elements");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("peekModelScenarios")
    void peekModel_variousScenarios(String description, int pushes, Model expectedTop, Model[] modelsToPush) {
        // Push the supplied models in order
        for (Model m : modelsToPush) {
            interpretationContext.pushModel(m);
        }
        // Exercise the method under test
        Model peeked = interpretationContext.peekModel();
        // Verify that the top of the stack is returned without removal
        assertSame(expectedTop, peeked, () -> "peekModel() should return the expected top model for scenario: " + description);
        // Verify stack integrity: popping should still yield the same top model
        Model popped = interpretationContext.popModel();
        assertSame(expectedTop, popped, () -> "popModel() after peekModel() should still return the same top model for scenario: " + description);
    }

    @Test
    void peekModel_throwsNullPointerException_whenInternalStackIsNull() throws Exception {
        // Use reflection to set the private 'modelStack' field to null.
        Field stackField = SaxEventInterpretationContext.class.getDeclaredField("modelStack");
        stackField.setAccessible(true);
        stackField.set(interpretationContext, null);
        // The method should now throw NPE because it attempts to call isEmpty()
        // on a null reference.
        assertThrows(NullPointerException.class, () -> interpretationContext.peekModel(), "peekModel() should throw NullPointerException when internal modelStack is null");
    }
}
