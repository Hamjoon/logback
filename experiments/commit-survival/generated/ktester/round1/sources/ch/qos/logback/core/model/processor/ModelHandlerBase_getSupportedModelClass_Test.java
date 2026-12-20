package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.security.Permission;
import static org.mockito.Mockito.mock;

@ExtendWith(MockitoExtension.class)
class ModelHandlerBase_getSupportedModelClass_Test {

    private Context mockContext;

    private ConcreteModelHandler handler;

    /**
     * Minimal concrete implementation – used for the default‑implementation tests.
     */
    private static class ConcreteModelHandler extends ModelHandlerBase {

        ConcreteModelHandler(Context context) {
            super(context);
        }

        @Override
        public void handle(ModelInterpretationContext intercon, Model model) {
            // No‑op – not needed for these tests
        }
    }

    /**
     * Sub‑class that overrides the method to return a custom model type.
     */
    private static class CustomModelHandler extends ModelHandlerBase {

        CustomModelHandler(Context context) {
            super(context);
        }

        @Override
        public void handle(ModelInterpretationContext intercon, Model model) {
            // No‑op
        }

        @Override
        protected Class<? extends Model> getSupportedModelClass() {
            return CustomModel.class;
        }
    }

    /**
     * Sub‑class that deliberately throws a {@link RuntimeException} from the method.
     */
    private static class ThrowingModelHandler extends ModelHandlerBase {

        ThrowingModelHandler(Context context) {
            super(context);
        }

        @Override
        public void handle(ModelInterpretationContext intercon, Model model) {
            // No‑op
        }

        @Override
        protected Class<? extends Model> getSupportedModelClass() {
            throw new RuntimeException("deliberate");
        }
    }

    /**
     * Simple custom model used by {@link CustomModelHandler}.
     */
    private static class CustomModel extends Model {
        // No extra behaviour required for the test
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a mock Context – the base class only stores it, no behaviour is required.
        mockContext = mock(Context.class);
        handler = new ConcreteModelHandler(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release references to help GC and avoid accidental reuse.
        handler = null;
        mockContext = null;
    }

    @Test
    void getSupportedModelClass_shouldReturnModelClass() {
        // GIVEN – a freshly instantiated concrete handler (already prepared in @BeforeEach)
        // WHEN
        Class<? extends Model> result = handler.getSupportedModelClass();
        // THEN
        assertNotNull(result, "The returned class should not be null");
        assertEquals(Model.class, result, "ModelHandlerBase#getSupportedModelClass is expected to return Model.class by default");
    }

    @Test
    void getSupportedModelClass_returnedClassIsAssignableFromModel() {
        Class<? extends Model> result = handler.getSupportedModelClass();
        assertTrue(Model.class.isAssignableFrom(result), "The returned class must be assignable from Model");
    }

    @Test
    void getSupportedModelClass_fullyQualifiedNameMatches() {
        Class<? extends Model> result = handler.getSupportedModelClass();
        assertEquals("ch.qos.logback.core.model.Model", result.getName(), "The fully‑qualified name of the returned class should be exactly the Model class");
    }

    @Test
    void getSupportedModelClass_multipleInvocations_returnSameReference() {
        Class<? extends Model> first = handler.getSupportedModelClass();
        Class<? extends Model> second = handler.getSupportedModelClass();
        assertSame(first, second, "Repeated calls must return the identical Class object");
    }

    @Test
    @Disabled("In the same package the protected method is accessible; IllegalAccessException is not thrown.")
    void reflection_withoutSetAccessible_throwsIllegalAccessException() throws Exception {
        Method m = ModelHandlerBase.class.getDeclaredMethod("getSupportedModelClass");
        // Do NOT call setAccessible(true)
        assertThrows(IllegalAccessException.class, () -> m.invoke(handler));
    }

    @Test
    void reflection_invokeOnNullTarget_throwsIllegalArgumentException() throws Exception {
        Method m = ModelHandlerBase.class.getDeclaredMethod("getSupportedModelClass");
        m.setAccessible(true);
        assertThrows(IllegalArgumentException.class, () -> m.invoke(null));
    }

    @Test
    void reflection_overriddenMethodThrowsInvocationTargetException() throws Exception {
        ThrowingModelHandler throwingHandler = new ThrowingModelHandler(mockContext);
        Method m = ModelHandlerBase.class.getDeclaredMethod("getSupportedModelClass");
        m.setAccessible(true);
        InvocationTargetException ite = assertThrows(InvocationTargetException.class, () -> m.invoke(throwingHandler));
        assertTrue(ite.getCause() instanceof RuntimeException, "The cause of InvocationTargetException should be the RuntimeException thrown by the override");
        assertEquals("deliberate", ite.getCause().getMessage());
    }

    @Test
    @Disabled("Simulating a SecurityManager that forbids setAccessible is JVM‑specific and often disabled.")
    void reflection_withSecurityManager_throwsSecurityException() throws Exception {
        // Install a restrictive SecurityManager that denies ReflectiveOperationPermission
        SecurityManager original = System.getSecurityManager();
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkPermission(Permission perm) {
                // Allow everything except setAccessible
                if (perm.getName().contains("setAccessible")) {
                    throw new SecurityException("Reflective access denied");
                }
            }
        });
        try {
            Method m = ModelHandlerBase.class.getDeclaredMethod("getSupportedModelClass");
            // This call should now fail with SecurityException
            assertThrows(SecurityException.class, () -> m.setAccessible(true));
        } finally {
            // Restore original security manager to avoid side‑effects on other tests
            System.setSecurityManager(original);
        }
    }

    @Test
    void overridden_getSupportedModelClass_returnsCustomModelClass() {
        CustomModelHandler customHandler = new CustomModelHandler(mockContext);
        Class<? extends Model> result = customHandler.getSupportedModelClass();
        assertEquals(CustomModel.class, result, "When overridden, getSupportedModelClass should return the custom model class");
    }

    @ParameterizedTest(name = "Base implementation should be assignable from {0}")
    @ValueSource(classes = { Model.class, CustomModel.class })
    void baseImplementation_isAssignableFromReturnedClass(Class<?> expected) {
        // The default implementation returns Model.class. We verify that the class
        // returned by the handler can be assigned from the expected class.
        Class<? extends Model> result = handler.getSupportedModelClass();
        assertTrue(result.isAssignableFrom(expected), () -> expected.getSimpleName() + " should be assignable to the returned class");
    }

    @Test
    void reflection_invokeOnNullTarget_throwsNullPointerException() throws Exception {
        Method m = ModelHandlerBase.class.getDeclaredMethod("getSupportedModelClass");
        m.setAccessible(true);
        // According to the JDK specification a non‑static method invoked on a null
        // target throws NullPointerException.
        assertThrows(NullPointerException.class, () -> m.invoke(null));
    }
}
