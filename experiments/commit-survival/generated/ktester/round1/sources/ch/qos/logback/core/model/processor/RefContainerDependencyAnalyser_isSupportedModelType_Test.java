package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class RefContainerDependencyAnalyser_isSupportedModelType_Test {

    private static Context mockContext;

    private RefContainerDependencyAnalyser analyser;

    /**
     * Simple {@link Model} implementation used for the positive test case.
     */
    static class DummyModel extends Model {
        // No additional behaviour required for the test
    }

    /**
     * Another {@link Model} implementation that does NOT match the expected type.
     */
    static class OtherModel extends Model {
        // No additional behaviour required for the test
    }

    /**
     * Simple {@link Model} implementation – used as the supported type in many tests.
     */
    static class SupportedModel extends Model {
    }

    /**
     * Subclass of {@link SupportedModel}.
     */
    static class SubSupportedModel extends SupportedModel {
    }

    /**
     * Abstract class used to test interface‑like matching (treated as a “supported interface”).
     */
    static abstract class SupportedInterface extends Model {
    }

    /**
     * Implementation of the “supported interface”.
     */
    static class ImplModel extends SupportedInterface {
    }

    /**
     * Abstract class used for negative interface‑based tests.
     */
    static abstract class UnrelatedInterface extends Model {
    }

    /**
     * Model implementing an unrelated “interface”.
     */
    static class OtherImpl extends UnrelatedInterface {
    }

    /**
     * Abstract base class – concrete subclass used for testing abstract support.
     */
    static abstract class AbstractSupportedModel extends Model {
    }

    /**
     * Concrete subclass of {@link AbstractSupportedModel}.
     */
    static class ConcreteSupportedModel extends AbstractSupportedModel {
    }

    /**
     * Simple class used in place of an enum (cannot extend a class).
     */
    static class Color extends Model {

        static final Color RED = new Color("RED");

        static final Color GREEN = new Color("GREEN");

        private final String name;

        private Color(String name) {
            this.name = name;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a mock Context – the analyser does not interact with it in the
        // isSupportedModelType method, but the constructor requires it.
        mockContext = mock(Context.class);
        // Initialise the analyser with DummyModel as the supported type.
        // We spy the instance so that we can verify the protected addError call.
        analyser = Mockito.spy(new RefContainerDependencyAnalyser(mockContext, DummyModel.class));
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure no leftover interactions affect other tests.
        if (analyser != null) {
            clearInvocations(analyser);
        }
        clearInvocations(mockContext);
    }

    private static Stream<Arguments> unsupportedModelProvider() {
        return Stream.of(Arguments.of(SupportedModel.class, null, "This handler can only handle models of type " + SupportedModel.class.getName()), Arguments.of(SupportedModel.class, new OtherModel(), "This handler can only handle models of type " + SupportedModel.class.getName()), Arguments.of(int.class, Integer.valueOf(7), "This handler can only handle models of type " + int.class.getName()));
    }

    @Test
    void shouldReturnTrueWhenModelIsInstanceOfSupportedClass() {
        // GIVEN
        Model model = new DummyModel();
        // WHEN
        boolean result = analyser.isSupportedModelType(model);
        // THEN
        assertTrue(result, "The method should return true for a supported model type");
        // No error should be logged.
        verify(analyser, never()).addError(anyString());
    }

    @Test
    void shouldReturnFalseAndLogErrorWhenModelIsNotSupported() {
        // GIVEN
        Model model = new OtherModel();
        // WHEN
        boolean result = analyser.isSupportedModelType(model);
        // THEN
        assertFalse(result, "The method should return false for an unsupported model type");
        // Verify that an appropriate error message was added.
        String expectedMessagePart = "This handler can only handle models of type " + DummyModel.class.getName();
        verify(analyser, times(1)).addError(expectedMessagePart);
    }

    @Test
    void shouldReturnTrueWhenModelIsExactSupportedClass() {
        analyser = Mockito.spy(new RefContainerDependencyAnalyser(mockContext, SupportedModel.class));
        Model model = new SupportedModel();
        boolean result = analyser.isSupportedModelType(model);
        assertTrue(result, "Expected true for exact class match");
        verify(analyser, never()).addError(anyString());
    }

    @Test
    void shouldReturnTrueWhenModelIsSubclassOfSupportedClass() {
        analyser = Mockito.spy(new RefContainerDependencyAnalyser(mockContext, SupportedModel.class));
        Model model = new SubSupportedModel();
        boolean result = analyser.isSupportedModelType(model);
        assertTrue(result, "Expected true for subclass instance");
        verify(analyser, never()).addError(anyString());
    }

    @Test
    void shouldReturnTrueWhenModelImplementsSupportedInterface() {
        analyser = Mockito.spy(new RefContainerDependencyAnalyser(mockContext, SupportedInterface.class));
        Model model = new ImplModel();
        boolean result = analyser.isSupportedModelType(model);
        assertTrue(result, "Expected true for interface implementation");
        verify(analyser, never()).addError(anyString());
    }

    @Test
    void shouldReturnTrueWhenModelIsConcreteSubclassOfAbstractSupportedClass() {
        analyser = Mockito.spy(new RefContainerDependencyAnalyser(mockContext, AbstractSupportedModel.class));
        Model model = new ConcreteSupportedModel();
        boolean result = analyser.isSupportedModelType(model);
        assertTrue(result, "Expected true for concrete subclass of abstract supported class");
        verify(analyser, never()).addError(anyString());
    }

    @Test
    void shouldReturnTrueWhenModelIsArrayInstanceMatchingArrayClass() {
        // modelClass = String[].class ; model = new String[]{"a","b"}
        analyser = Mockito.spy(new RefContainerDependencyAnalyser(mockContext, String[].class));
        @SuppressWarnings("unchecked")
        Model model = (Model) (Object) new String[] { "a", "b" };
        boolean result = analyser.isSupportedModelType(model);
        assertTrue(result, "Expected true for matching array type");
        verify(analyser, never()).addError(anyString());
    }

    @Test
    void shouldReturnTrueWhenModelIsEnumConstant() {
        analyser = Mockito.spy(new RefContainerDependencyAnalyser(mockContext, Color.class));
        Model model = Color.RED;
        boolean result = analyser.isSupportedModelType(model);
        assertTrue(result, "Expected true for enum constant");
        verify(analyser, never()).addError(anyString());
    }

    @Test
    void shouldReturnFalseAndLogErrorWhenModelIsDifferentClass() {
        analyser = Mockito.spy(new RefContainerDependencyAnalyser(mockContext, SupportedModel.class));
        Model model = new OtherModel();
        boolean result = analyser.isSupportedModelType(model);
        assertFalse(result, "Expected false for unsupported model type");
        String expected = "This handler can only handle models of type " + SupportedModel.class.getName();
        verify(analyser, times(1)).addError(expected);
    }

    @Test
    void shouldReturnFalseAndLogErrorWhenModelIsNull() {
        analyser = Mockito.spy(new RefContainerDependencyAnalyser(mockContext, SupportedModel.class));
        Model model = null;
        boolean result = analyser.isSupportedModelType(model);
        assertFalse(result, "Expected false when model is null");
        String expected = "This handler can only handle models of type " + SupportedModel.class.getName();
        verify(analyser, times(1)).addError(expected);
    }

    @Test
    void shouldReturnFalseAndLogErrorWhenModelImplementsUnrelatedInterface() {
        analyser = Mockito.spy(new RefContainerDependencyAnalyser(mockContext, SupportedInterface.class));
        Model model = new OtherImpl();
        boolean result = analyser.isSupportedModelType(model);
        assertFalse(result, "Expected false for unrelated interface implementation");
        String expected = "This handler can only handle models of type " + SupportedInterface.class.getName();
        verify(analyser, times(1)).addError(expected);
    }

    @Test
    void shouldReturnFalseAndLogErrorWhenPrimitiveClassDoesNotMatch() {
        analyser = Mockito.spy(new RefContainerDependencyAnalyser(mockContext, int.class));
        // unchecked cast, model is not an int
        Model model = (Model) (Object) Integer.valueOf(5);
        boolean result = analyser.isSupportedModelType(model);
        assertFalse(result, "Expected false when modelClass is primitive and model is wrapper");
        // "int"
        String expected = "This handler can only handle models of type " + int.class.getName();
        verify(analyser, times(1)).addError(expected);
    }

    @ParameterizedTest(name = "[{index}] modelClass={0}, model={1}")
    @MethodSource("unsupportedModelProvider")
    void shouldLogExactErrorMessageWhenUnsupported(Class<?> modelClass, Object modelObj, String expectedMessage) {
        analyser = Mockito.spy(new RefContainerDependencyAnalyser(mockContext, modelClass));
        // The method signature requires a Model; we cast uncheckedly.
        @SuppressWarnings("unchecked")
        Model model = (Model) modelObj;
        boolean result = analyser.isSupportedModelType(model);
        assertFalse(result, "Expected false for unsupported model");
        verify(analyser, times(1)).addError(expectedMessage);
    }

    @Test
    void shouldThrowNPEWhenModelClassIsNull_andModelIsNull() {
        analyser = new RefContainerDependencyAnalyser(mockContext, null);
        assertThrows(NullPointerException.class, () -> analyser.isSupportedModelType(null), "Expected NPE when modelClass is null");
    }

    @Test
    void shouldThrowNPEWhenModelClassIsNull_andModelIsNonNull() {
        analyser = new RefContainerDependencyAnalyser(mockContext, null);
        Model model = new SupportedModel();
        assertThrows(NullPointerException.class, () -> analyser.isSupportedModelType(model), "Expected NPE when modelClass is null even with a non‑null model");
    }
}
