package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.AppenderRefModel;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.model.Model;

@ExtendWith(MockitoExtension.class)
class AppenderRefDependencyAnalyser_getSupportedModelClass_Test {

    @Mock
    private Context // injected by Mockito
    mockContext;

    private AppenderRefDependencyAnalyser analyser;

    /**
     * Concrete subclass that does **not** override {@code getSupportedModelClass()}.
     * It should inherit the behaviour from {@link AppenderRefDependencyAnalyser}.
     */
    static class DummyAnalyser extends AppenderRefDependencyAnalyser {

        DummyAnalyser(Context ctx) {
            super(ctx);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // The mock Context is already created by the @Mock annotation.
        analyser = new AppenderRefDependencyAnalyser(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse.
        analyser = null;
    }

    @Test
    void getSupportedModelClass_returnsAppenderRefModelClass() {
        // Given – analyser is already instantiated in @BeforeEach
        // When
        Class<AppenderRefModel> supportedClass = analyser.getSupportedModelClass();
        // Then
        assertNotNull(supportedClass, "Supported model class should not be null");
        assertEquals(AppenderRefModel.class, supportedClass, "getSupportedModelClass should return AppenderRefModel.class");
    }

    @Test
    @DisplayName("Returned class is assignable to Model")
    void returnedClass_isAssignableToModel() {
        Class<AppenderRefModel> returned = analyser.getSupportedModelClass();
        assertTrue(Model.class.isAssignableFrom(returned), "Returned class must be assignable to the generic Model type");
    }

    @Test
    @DisplayName("Returned class is not an interface")
    void returnedClass_isConcreteClass() {
        Class<AppenderRefModel> returned = analyser.getSupportedModelClass();
        assertFalse(returned.isInterface(), "Returned class should represent a concrete class, not an interface");
    }

    @Test
    @DisplayName("Returned class is not assignable to unrelated type (Runnable)")
    void returnedClass_notAssignableToRunnable() {
        Class<AppenderRefModel> returned = analyser.getSupportedModelClass();
        assertFalse(Runnable.class.isAssignableFrom(returned), "Returned class must not be assignable to Runnable");
    }

    @Test
    @DisplayName("Fully qualified name matches expected")
    void returnedClass_hasCorrectQualifiedName() {
        Class<AppenderRefModel> returned = analyser.getSupportedModelClass();
        assertEquals("ch.qos.logback.core.model.AppenderRefModel", returned.getName(), "Fully qualified class name should match the expected model class name");
    }

    @Test
    @DisplayName("Multiple invocations on the same instance return the same Class object")
    void multipleInvocations_returnSameClassInstance() {
        Class<AppenderRefModel> first = analyser.getSupportedModelClass();
        Class<AppenderRefModel> second = analyser.getSupportedModelClass();
        assertSame(first, second, "Repeated calls must return the identical Class instance");
    }

    @Test
    @DisplayName("Two separate analyser instances return the identical Class object")
    void crossInstanceConsistency() {
        // Create a second analyser (using the same mock – the context is irrelevant for this method)
        AppenderRefDependencyAnalyser another = new AppenderRefDependencyAnalyser(mockContext);
        Class<AppenderRefModel> first = analyser.getSupportedModelClass();
        Class<AppenderRefModel> second = another.getSupportedModelClass();
        assertSame(first, second, "Different instances must return the same Class object for the supported model");
    }

    @Test
    @DisplayName("Subclass without override inherits the same supported model class")
    void subclassInheritance_returnsSameClass() {
        DummyAnalyser dummy = new DummyAnalyser(mockContext);
        Class<AppenderRefModel> fromBase = analyser.getSupportedModelClass();
        Class<AppenderRefModel> fromDummy = dummy.getSupportedModelClass();
        assertSame(fromBase, fromDummy, "Subclass should inherit the same getSupportedModelClass() implementation");
    }
}
