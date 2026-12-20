package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.*;
import java.util.stream.Stream;

class RefContainerDependencyAnalyser_isSupportedModelType_Test {

    /**
     * Mocked Logback context – no real behaviour is required for these tests.
     */
    private Context context;

    /**
     * A concrete subclass of {@link RefContainerDependencyAnalyser} that exposes the
     * protected {@code isSupportedModelType} method and captures calls to {@code addError}.
     */
    private static class TestAnalyser extends RefContainerDependencyAnalyser {

        /**
         * Holds the last error message passed to {@code addError}.
         */
        private String lastErrorMessage;

        TestAnalyser(Context ctx, Class<?> modelClass) {
            super(ctx, modelClass);
        }

        /**
         * Public wrapper so the test can invoke the protected method.
         */
        boolean callIsSupportedModelType(Model model) {
            return super.isSupportedModelType(model);
        }

        @Override
        public void addError(String msg) {
            // Capture the message instead of delegating to the real implementation.
            this.lastErrorMessage = msg;
        }

        /**
         * Allows the test to inspect the captured error message.
         */
        String getLastErrorMessage() {
            return lastErrorMessage;
        }
    }

    /**
     * Simple {@link Model} implementation used as a positive match in the original tests.
     */
    private static class DummyModel extends Model {
        // No additional behaviour needed.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh mock Context for each test.
        context = mock(Context.class);
    }

    private static Stream<Arguments> supportedModelProvider() {
        return Stream.of(// Direct match: String.class
        Arguments.of(String.class, "test string"), // Subclass match: Number.class with Integer instance
        Arguments.of(Number.class, Integer.valueOf(42)), // Interface implementation: List.class with ArrayList instance
        Arguments.of(List.class, new ArrayList<>()), // Object base class: Object.class with HashMap instance
        Arguments.of(Object.class, new HashMap<>()));
    }

    private static Stream<Arguments> unsupportedModelProvider() {
        return Stream.of(// Different class: configured String.class, model Date
        Arguments.of(String.class, new Date()), // Null model: configured String.class, model null
        Arguments.of(String.class, null), // Primitive class mismatch: configured int.class, model Integer
        Arguments.of(int.class, Integer.valueOf(5)));
    }

    /**
     * The {@code isSupportedModelType} method expects a {@link Model} instance.
     * For the purpose of these tests we accept any {@code Object} and, if it
     * does not already implement {@link Model}, we wrap it in an anonymous
     * {@link Model} implementation that simply returns the underlying object
     * via {@code toString()} (the actual content is irrelevant for the logic
     * under test).
     */
    private static Model wrapIfNeeded(Object obj) {
        if (obj == null) {
            // null is a valid argument for the method under test
            return null;
        }
        if (obj instanceof Model) {
            return (Model) obj;
        }
        // Anonymous subclass of Model that delegates to the original object's class for instanceof checks.
        return new Model() {

            @Override
            public String toString() {
                return obj.toString();
            }
        };
    }

    @Test
    void shouldReturnTrueWhenModelIsInstanceOfConfiguredClass() {
        // GIVEN
        TestAnalyser analyser = new TestAnalyser(context, DummyModel.class);
        Model model = new DummyModel();
        // WHEN
        boolean supported = analyser.callIsSupportedModelType(model);
        // THEN
        assertTrue(supported, "The analyser should accept a model that matches the configured class");
        assertNull(analyser.getLastErrorMessage(), "No error should be recorded for a supported model");
    }

    @Test
    void shouldReturnFalseAndRecordErrorWhenModelIsNotInstanceOfConfiguredClass() {
        // GIVEN
        TestAnalyser analyser = new TestAnalyser(context, DummyModel.class);
        // a model that is NOT a DummyModel
        Model unrelatedModel = mock(Model.class);
        // WHEN
        boolean supported = analyser.callIsSupportedModelType(unrelatedModel);
        // THEN
        assertFalse(supported, "The analyser should reject a model that does not match the configured class");
        String error = analyser.getLastErrorMessage();
        assertNotNull(error, "An error message should be recorded for an unsupported model");
        assertTrue(error.contains(DummyModel.class.getName()), "Error message should contain the expected model class name");
    }

    @Test
    void shouldThrowNullPointerExceptionWhenModelClassIsNull() {
        // GIVEN
        TestAnalyser analyser = new TestAnalyser(context, null);
        Model someModel = wrapIfNeeded(new Object());
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> analyser.callIsSupportedModelType(someModel), "Invoking isSupportedModelType with a null modelClass must throw NPE");
    }
}
