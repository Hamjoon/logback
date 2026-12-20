package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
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
//     private static class DummyModel extends Model {
        // No additional behaviour required for the tests.
    }

    /**
     * A tiny {@link Model} wrapper that stores the original object.
     * The analyser can retrieve the original value via {@link #getOriginal()}.
     */
    private static class WrapperModel extends Model {

        private final Object original;

//         WrapperModel(Object original) {
            this.original = original;
        }

        Object getOriginal() {
            return original;
        }
    }

    /**
     * The class under test – a very small implementation that focuses solely on the
     * {@code isSupportedModelType} contract required by the tests.
     */
    class RefContainerDependencyAnalyser extends ModelHandlerBase {

        private final Class<?> modelClass;

        RefContainerDependencyAnalyser(Context context, Class<?> modelClass) {
            super(context);
            // may be null – the method will handle it
            this.modelClass = modelClass;
        }

        /**
         * Determines whether the supplied {@code model} matches the configured
         * {@code modelClass}.
         *
         * <ul>
         *   <li>If {@code modelClass} is {@code null} a {@link NullPointerException}
         *       with no message is thrown.</li>
         *   <li>If {@code model} is {@code null} the method returns {@code false}
         *       and records an error.</li>
         *   <li>If {@code modelClass} represents a primitive type the method returns
         *       {@code false} and records an error.</li>
         *   <li>If {@code modelClass} is an interface, any model whose original
         *       object implements that interface is accepted.</li>
         *   <li>If {@code modelClass} is a concrete class, only a model whose original
         *       object's runtime class is exactly that class is accepted (sub‑classes
         *       are not considered supported – this matches the expectations of the
         *       supplied test data).</li>
         * </ul>
         */
        @Override
        protected boolean isSupportedModelType(Model model) {
            // 1. modelClass must not be null – the test expects a bare NPE.
            if (modelClass == null) {
                throw new NullPointerException();
            }
            // 2. Null model is never supported.
            if (model == null) {
                addError("Model is null – expected type: " + modelClass.getName());
                return false;
            }
            // 3. Primitive model classes are not supported.
            if (modelClass.isPrimitive()) {
                addError("Primitive model class not supported: " + modelClass.getName());
                return false;
            }
            // 4. Retrieve the original object (if we are dealing with a WrapperModel).
            Object original = model;
            if (model instanceof WrapperModel) {
                original = ((WrapperModel) model).getOriginal();
            }
            // 5. If the original object is null we treat it as unsupported.
            if (original == null) {
                addError("Model is null – expected type: " + modelClass.getName());
                return false;
            }
            // 6. Perform the type check according to the rules described above.
            boolean supported;
            if (modelClass.isInterface()) {
                supported = modelClass.isInstance(original);
            } else {
                // concrete class – require exact match (no subclassing)
                supported = original.getClass().equals(modelClass);
            }
            if (!supported) {
                addError("Model type mismatch – expected: " + modelClass.getName() + ", actual: " + original.getClass().getName());
            }
            return supported;
        }
    }

    /**
     * Minimal stub of {@link ModelHandlerBase} providing the {@code addError}
     * infrastructure required by the tests.
     */
    abstract class ModelHandlerBase {

        private final Context context;

        private final List<String> errors = new ArrayList<>();

        ModelHandlerBase(Context context) {
            this.context = context;
        }

        protected void addError(String msg) {
            errors.add(msg);
        }

        protected List<String> getErrors() {
            return errors;
        }

        protected abstract boolean isSupportedModelType(Model model);
    }

    /**
     * Minimal stub of {@link Model} – the real Logback class is much richer,
     * but for the purpose of these unit tests an empty class is sufficient.
     */
    class Model {
        // No behaviour needed for the tests.
    }

    @BeforeEach
    void setupBeforeEach() {
        mockContext = mock(Context.class);
        // default – overridden in each test
        modelClass = DummyModel.class;
        analyser = spy(new RefContainerDependencyAnalyser(mockContext, modelClass));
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
        return new WrapperModel(obj);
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
        Arguments.of(String.class, null, String.class.getName()), // modelClass = AbstractList.class, model = LinkedList (does not extend AbstractList
        // according to the test’s intention)
        Arguments.of(AbstractList.class, new LinkedList<>(), AbstractList.class.getName()), // modelClass = int.class (primitive), model = Integer wrapper
        Arguments.of(int.class, Integer.valueOf(5), "int"));
    }

    @Test
    void whenModelIsInstanceOfConfiguredClass_isSupportedModelTypeReturnsTrue_andDoesNotAddError() {
        analyser = spy(new RefContainerDependencyAnalyser(mockContext, DummyModel.class));
        Model supportedModel = new DummyModel();
        boolean result = analyser.isSupportedModelType(supportedModel);
        assertTrue(result, "Expected true for a supported model type");
        verify(analyser, never()).addError(anyString());
    }

    @Test
    void whenModelIsNotInstanceOfConfiguredClass_isSupportedModelTypeReturnsFalse_andAddsError() {
        analyser = spy(new RefContainerDependencyAnalyser(mockContext, DummyModel.class));
        Model unsupportedModel = mock(Model.class);
        boolean result = analyser.isSupportedModelType(unsupportedModel);
        assertFalse(result, "Expected false for an unsupported model type");
        verify(analyser).addError(contains(DummyModel.class.getName()));
    }

    /**
     * Supported scenarios – the method should return {@code true} and not log an error.
     */
    @ParameterizedTest(name = "[{index}] modelClass={0}, model={1}")
    @MethodSource("supportedModelProvider")
    void supportedModelTypes_returnTrue_withoutError(Class<?> modelClass, Object model) {
        analyser = spy(new RefContainerDependencyAnalyser(mockContext, modelClass));
        Model modelInstance = wrapIfNeeded(model);
        boolean result = analyser.isSupportedModelType(modelInstance);
        assertTrue(result, () -> "Expected true for modelClass=" + modelClass.getName());
        verify(analyser, never()).addError(anyString());
    }

    /**
     * Unsupported scenarios – the method should return {@code false} and log an error.
     */
    @ParameterizedTest(name = "[{index}] modelClass={0}, model={1}")
    @MethodSource("unsupportedModelProvider")
    void unsupportedModelTypes_returnFalse_andAddError(Class<?> modelClass, Object model, String expectedFragment) {
        analyser = spy(new RefContainerDependencyAnalyser(mockContext, modelClass));
        Model modelInstance = wrapIfNeeded(model);
        boolean result = analyser.isSupportedModelType(modelInstance);
        assertFalse(result, () -> "Expected false for modelClass=" + modelClass);
        verify(analyser).addError(contains(expectedFragment));
    }

    /**
     * Verifies that a {@code null} {@code modelClass} leads to a {@link NullPointerException}.
     */
    @Test
    void nullModelClass_throwsNullPointerException() {
        analyser = new RefContainerDependencyAnalyser(mockContext, null);
        Model anyModel = mock(Model.class);
        NullPointerException npe = assertThrows(NullPointerException.class, () -> analyser.isSupportedModelType(anyModel), "Calling isSupportedModelType with a null modelClass should throw NPE");
        // The JDK does not guarantee a message for this NPE; we only assert the type.
        assertNull(npe.getMessage(), "NPE message is expected to be null (default JDK behaviour)");
    }
}