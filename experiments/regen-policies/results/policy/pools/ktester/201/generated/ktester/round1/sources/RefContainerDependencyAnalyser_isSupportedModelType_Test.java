package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class RefContainerDependencyAnalyser_isSupportedModelType_Test {

    private RefContainerDependencyAnalyser analyser;

    private Context mockContext;

    private Class<?> modelClass;

    private DummyModel supportedModel;

    private Model unsupportedModel;

    /**
     * Simple concrete implementation of {@link Model} used for testing.
     */
    private static class DummyModel extends Model {
        // No additional behaviour required for the tests.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Mock the Context – the analyser only stores it, no behaviour is needed.
        mockContext = mock(Context.class);
        // The analyser will accept DummyModel instances.
        modelClass = DummyModel.class;
        // Create a real analyser instance and spy on it so we can verify protected calls.
        analyser = spy(new RefContainerDependencyAnalyser(mockContext, modelClass));
        // Prepare model instances.
        // instance of modelClass
        supportedModel = new DummyModel();
        // not an instance of modelClass
        unsupportedModel = mock(Model.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks/spies to avoid cross‑test interference.
        clearInvocations(mockContext, analyser);
    }

    /**
     * Wraps primitive or non‑Model objects into a {@link Model} instance.
     * For the purpose of these tests the concrete type does not matter – we
     * simply use a Mockito mock when the object is already a {@link Model}.
     */
    private Model wrapIfNeeded(Object obj) {
        if (obj instanceof Model) {
            return (Model) obj;
        }
        // For simple objects (String, Integer, etc.) we create a dummy Model that
        // holds the object as a field – the analyser only checks the type, not the content.
        Model mockModel = mock(Model.class);
        // No further stubbing required.
        return mockModel;
    }

    /**
     * Data provider for supported model types.
     */
    private static Stream<Arguments> supportedModelProvider() {
        return Stream.of(// String.class with a String instance
        Arguments.of(String.class, "test"), // java.util.ArrayList.class with an ArrayList instance
        Arguments.of(ArrayList.class, new ArrayList<>()), // java.util.List (interface) with an ArrayList implementation
        Arguments.of(List.class, new ArrayList<>()), // java.lang.Object with any non‑null object
        Arguments.of(Object.class, "any"));
    }

    /**
     * Data provider for unsupported model types.
     */
    private static Stream<Arguments> unsupportedModelProvider() {
        return Stream.of(// modelClass = String.class, model = Integer (different type)
        Arguments.of(String.class, Integer.valueOf(42), String.class.getName()), // modelClass = String.class, model = null
        Arguments.of(String.class, null, String.class.getName()), // modelClass = AbstractList.class, model = LinkedList (does not extend AbstractList)
        Arguments.of(AbstractList.class, new LinkedList<>(), AbstractList.class.getName()), // modelClass = int.class (primitive), model = Integer wrapper
        Arguments.of(int.class, Integer.valueOf(5), "int"));
    }

    @Test
    void whenModelIsInstanceOfConfiguredClass_isSupportedModelTypeReturnsTrue_andDoesNotAddError() {
        // GIVEN – a handler configured for DummyModel and a matching instance.
        analyser = spy(new RefContainerDependencyAnalyser(mockContext, DummyModel.class));
        Model supportedModel = new DummyModel();
        // WHEN
        boolean result = analyser.isSupportedModelType(supportedModel);
        // THEN
        assertTrue(result, "Expected true for a supported model type");
        verify(analyser, never()).addError(anyString());
    }

    @Test
    void whenModelIsNotInstanceOfConfiguredClass_isSupportedModelTypeReturnsFalse_andAddsError() {
        // GIVEN – a handler configured for DummyModel but receiving a different model.
        analyser = spy(new RefContainerDependencyAnalyser(mockContext, DummyModel.class));
        Model unsupportedModel = mock(Model.class);
        // WHEN
        boolean result = analyser.isSupportedModelType(unsupportedModel);
        // THEN
        assertFalse(result, "Expected false for an unsupported model type");
        verify(analyser).addError(contains(DummyModel.class.getName()));
    }

    /**
     * Supported scenarios – the method should return {@code true} and not log an error.
     */
    @ParameterizedTest(name = "[{index}] modelClass={0}, model={1}")
    @MethodSource("supportedModelProvider")
    void supportedModelTypes_returnTrue_withoutError(Class<?> modelClass, Object model) {
        // Arrange
        analyser = spy(new RefContainerDependencyAnalyser(mockContext, modelClass));
        Model modelInstance = wrapIfNeeded(model);
        // Act
        boolean result = analyser.isSupportedModelType(modelInstance);
        // Assert
        assertTrue(result, () -> "Expected true for modelClass=" + modelClass.getName());
        verify(analyser, never()).addError(anyString());
    }

    /**
     * Unsupported scenarios – the method should return {@code false} and log an error.
     */
    @ParameterizedTest(name = "[{index}] modelClass={0}, model={1}")
    @MethodSource("unsupportedModelProvider")
    void unsupportedModelTypes_returnFalse_andAddError(Class<?> modelClass, Object model, String expectedFragment) {
        // Arrange
        analyser = spy(new RefContainerDependencyAnalyser(mockContext, modelClass));
        Model modelInstance = wrapIfNeeded(model);
        // Act
        boolean result = analyser.isSupportedModelType(modelInstance);
        // Assert
        assertFalse(result, () -> "Expected false for modelClass=" + modelClass);
        verify(analyser).addError(contains(expectedFragment));
    }

    /**
     * Verifies that a {@code null} {@code modelClass} leads to a {@link NullPointerException}.
     */
    @Test
    void nullModelClass_throwsNullPointerException() {
        // Arrange – construct the handler with a null modelClass.
        analyser = new RefContainerDependencyAnalyser(mockContext, null);
        Model anyModel = mock(Model.class);
        // Act & Assert
        NullPointerException npe = assertThrows(NullPointerException.class, () -> analyser.isSupportedModelType(anyModel), "Calling isSupportedModelType with a null modelClass should throw NPE");
        // The JDK does not guarantee a message for this NPE; we only assert the type.
        assertNull(npe.getMessage(), "NPE message is expected to be null (default JDK behaviour)");
    }
}
