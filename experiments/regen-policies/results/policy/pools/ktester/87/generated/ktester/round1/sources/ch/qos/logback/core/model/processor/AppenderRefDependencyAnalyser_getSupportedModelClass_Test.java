package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.AppenderRefModel;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.model.Model;
import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class AppenderRefDependencyAnalyser_getSupportedModelClass_Test {

    @Mock
    private Context // Mockito will initialise this mock
    mockContext;

    private AppenderRefDependencyAnalyser analyser;

    @BeforeEach
    void setupBeforeEach() {
        // The analyser only needs a Context; we provide the mocked one.
        analyser = new AppenderRefDependencyAnalyser(mockContext);
    }

    @Test
    @DisplayName("getSupportedModelClass should return AppenderRefModel.class")
    void testGetSupportedModelClass_returnsAppenderRefModelClass() {
        // When
        Class<AppenderRefModel> result = analyser.getSupportedModelClass();
        // Then
        assertEquals(AppenderRefModel.class, result, "The supported model class should be AppenderRefModel.class");
    }

    @Test
    @DisplayName("Returned class should be assignable to Model")
    void testReturnedClassIsAssignableToModel() {
        Class<?> returned = analyser.getSupportedModelClass();
        // AppenderRefModel implements/extends Model, therefore assignable.
        assertTrue(Model.class.isAssignableFrom(returned), "Returned class must be assignable to Model");
    }

    @Test
    @DisplayName("Returned class should not be equal to an unrelated class (String)")
    void testReturnedClassNotEqualToString() {
        Class<?> returned = analyser.getSupportedModelClass();
        assertNotEquals(String.class, returned, "Returned class must not be equal to String.class");
    }

    @Test
    @DisplayName("Two consecutive calls return the exact same Class object")
    void testReferenceEqualityAcrossCalls() {
        Class<?> firstCall = analyser.getSupportedModelClass();
        Class<?> secondCall = analyser.getSupportedModelClass();
        assertSame(firstCall, secondCall, "Consecutive calls should return the same Class reference");
    }

    @Test
    @DisplayName("Model.class should NOT be assignable FROM the returned class (direction check)")
    void testModelNotAssignableFromReturnedClass() {
        Class<?> returned = analyser.getSupportedModelClass();
        // The direction Model.class.isAssignableFrom(returned) is true for a proper hierarchy.
        // Here we explicitly verify the opposite direction to ensure we understand assignability.
        assertFalse(returned.isAssignableFrom(Model.class), "Returned class should not be assignable from Model.class (wrong direction)");
    }

    @Test
    @DisplayName("Package name of the returned class matches expected package")
    void testPackageNameMatches() {
        Class<?> returned = analyser.getSupportedModelClass();
        assertEquals("ch.qos.logback.core.model", returned.getPackage().getName(), "Package name of the returned class should be 'ch.qos.logback.core.model'");
    }

    @Test
    @DisplayName("Returned class must not be abstract")
    void testReturnedClassIsNotAbstract() {
        Class<?> returned = analyser.getSupportedModelClass();
        assertFalse(Modifier.isAbstract(returned.getModifiers()), "Returned class should not be abstract");
    }

    @Test
    @DisplayName("Returned class must have a public no‑argument constructor")
    void testPublicNoArgConstructorExists() throws NoSuchMethodException {
        Class<?> returned = analyser.getSupportedModelClass();
        // Attempt to retrieve a public zero‑argument constructor.
        Constructor<?> ctor = returned.getConstructor();
        assertTrue(Modifier.isPublic(ctor.getModifiers()), "The no‑arg constructor should be public");
    }
}
