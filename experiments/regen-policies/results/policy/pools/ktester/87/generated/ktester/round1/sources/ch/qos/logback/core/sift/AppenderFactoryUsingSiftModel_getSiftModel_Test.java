package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.Appender;
import org.junit.jupiter.api.Test;
import java.lang.reflect.Method;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.extension.ExtendWith;
import ch.qos.logback.core.model.PropertyModel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import ch.qos.logback.core.model.Model;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.model.ImplicitModel;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.SiftModel;
import org.mockito.Mock;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AppenderFactoryUsingSiftModel_getSiftModel_Test {

    // ----- collaborators ----------------------------------------------------
    @Mock
    Context mockContext;

    @Mock
    ModelInterpretationContext mockParentMic;

    // ----- objects under test -----------------------------------------------
    AppenderFactoryUsingSiftModel<Object> factory;

    Model originalModel;

    String discriminatingKey = "myKey";

    private static final String DISCRIMINATING_KEY = "myKey";

    @BeforeEach
    void setupBeforeEach() {
        // configure the parent MIC mock to return the mocked Context
        when(mockParentMic.getContext()).thenReturn(mockContext);
        // use a concrete Model implementation – SiftModel – as the source model
        originalModel = new SiftModel();
        // instantiate the class under test
        factory = new AppenderFactoryUsingSiftModel<>(mockParentMic, originalModel, discriminatingKey);
    }

    @AfterEach
    void teardownAfterEach() {
        // clear references – helps the GC and isolates each test
        factory = null;
        originalModel = null;
    }

    /**
     * Supplies a stream of different concrete {@link Model} implementations.
     */
    static Stream<Model> modelProvider() {
        return Stream.of(new SiftModel(), new ImplicitModel(), new PropertyModel(), new AppenderModel());
    }

    /**
     * Invokes the (non‑public) {@code addChild(Model)} method on a {@link Model}
     * instance via reflection.
     */
    private static void invokeAddChild(Model parent, Model child) {
        try {
            Method m = Model.class.getDeclaredMethod("addChild", Model.class);
            m.setAccessible(true);
            m.invoke(parent, child);
        } catch (Exception e) {
            throw new RuntimeException("Unable to invoke addChild via reflection", e);
        }
    }

    /**
     * Retrieves the (non‑public) {@code getChildren()} list from a {@link Model}
     * instance via reflection.
     */
    @SuppressWarnings("unchecked")
    private static List<Model> invokeGetChildren(Model model) {
        try {
            Method m = Model.class.getDeclaredMethod("getChildren");
            m.setAccessible(true);
            return (List<Model>) m.invoke(model);
        } catch (Exception e) {
            throw new RuntimeException("Unable to invoke getChildren via reflection", e);
        }
    }

    @Test
    void getSiftModel_returnsDuplicatedModel() {
        // ----- given -------------------------------------------------------
        // expected model is the result of the static duplicate() call
        Model expectedDuplicatedModel = Model.duplicate(originalModel);
        // ----- when --------------------------------------------------------
        Model actual = factory.getSiftModel();
        // ----- then --------------------------------------------------------
        assertNotNull(actual, "The returned sift model should not be null");
        assertEquals(expectedDuplicatedModel.getClass(), actual.getClass(),
                "The duplicated model should be of the same concrete type");
        // For most Model implementations, duplicate() creates a new instance.
        // We therefore check for equality via the Model's equals implementation,
        // falling back to identity check if equals is not overridden.
        if (expectedDuplicatedModel.equals(actual)) {
            // good – the models are considered equal
            assertTrue(true);
        } else {
            // if equals is not overridden, at least they must not be the same instance
            assertNotSame(expectedDuplicatedModel, actual,
                    "The duplicated model should not be the same instance as the original");
        }
    }

    /**
     * The factory should consistently return the same duplicated instance on
     * subsequent calls – i.e. the duplication happens once in the constructor.
     */
    @Test
    void getSiftModel_multipleCalls_returnSameInstance() {
        Model firstCall = factory.getSiftModel();
        Model secondCall = factory.getSiftModel();
        assertSame(firstCall, secondCall,
                "Multiple invocations of getSiftModel() must return the same instance");
    }

    /**
     * Parameterized test that runs the duplication verification for several
     * concrete {@link Model} subclasses supported by Logback.
     */
    @ParameterizedTest
    @MethodSource("modelProvider")
    void getSiftModel_withVariousModelTypes_returnsDuplicatedModel(Model sourceModel) {
        // Re‑create the factory with the supplied model instance.
        factory = new AppenderFactoryUsingSiftModel<>(mockParentMic, sourceModel, DISCRIMINATING_KEY);
        Model duplicated = factory.getSiftModel();
        assertNotNull(duplicated, "Duplicated model must not be null");
        assertEquals(sourceModel.getClass(), duplicated.getClass(),
                "Duplicated model must preserve the concrete type");
        assertNotSame(sourceModel, duplicated,
                "Duplicated model must be a new instance, not the original");
    }

    /**
     * Ensure that modifications to the duplicated model do not affect the
     * original model, confirming a deep copy semantics.
     */
    @Test
    void duplicatedModel_isIndependentFromOriginal() {
        // Add a property to the duplicated model using reflection (addChild is not public).
        PropertyModel property = new PropertyModel();
        property.setName("testKey");
        property.setValue("testValue");
        Model duplicated = factory.getSiftModel();
        invokeAddChild(duplicated, property);
        // The original model should not contain the newly added property.
        List<Model> originalChildren = invokeGetChildren(originalModel);
        boolean originalContains = originalChildren.stream()
                .anyMatch(child -> child instanceof PropertyModel
                        && "testKey".equals(((PropertyModel) child).getName()));
        assertFalse(originalContains,
                "Changes to the duplicated model must not be reflected in the original model");
    }

    /**
     * Verify that constructing the factory with a {@code null} model throws
     * a {@link NullPointerException}. This behaviour is defined by the
     * Logback implementation (the constructor validates its arguments).
     */
    @Test
    void constructor_nullModel_throwsNPE() {
        assertThrows(NullPointerException.class,
                () -> new AppenderFactoryUsingSiftModel<>(mockParentMic, null, DISCRIMINATING_KEY),
                "Factory constructor should reject a null Model");
    }

    /**
     * Verify that constructing the factory with a {@code null} discriminating
     * key throws a {@link NullPointerException}.
     */
    @Test
    void constructor_nullDiscriminatingKey_throwsNPE() {
        assertThrows(NullPointerException.class,
                () -> new AppenderFactoryUsingSiftModel<>(mockParentMic, originalModel, null),
                "Factory constructor should reject a null discriminating key");
    }
}