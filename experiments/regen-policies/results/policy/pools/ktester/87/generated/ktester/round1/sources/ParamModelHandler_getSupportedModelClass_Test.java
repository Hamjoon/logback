package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.ParamModel;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.model.Model;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.security.Permission;
// added for the corrected assertion
import ch.qos.logback.core.model.NamedModel;

@ExtendWith(MockitoExtension.class)
class ParamModelHandler_getSupportedModelClass_Test {

    @Mock
    Context // mocked Context – no behaviour needed
    mockContext;

    // real instance, requires a Context
    BeanDescriptionCache beanDescriptionCache;

    // class under test
    ParamModelHandler handler;

    /**
     * Simulates a subclass located in a different package. The class itself is
     * declared as a public static class, but we treat it as if it were in another
     * package for the purpose of the illegal‑access reflection test.
     */
    public static class SubclassDifferentPackage extends ParamModelHandler {

        public SubclassDifferentPackage(Context ctx, BeanDescriptionCache cache) {
            super(ctx, cache);
        }
    }

    /**
     * Subclass that overrides {@code getSupportedModelClass()} to throw an
     * {@link IllegalStateException}. Used to verify that reflection wraps the
     * exception in {@link InvocationTargetException}.
     */
    public static class OverridingSubclass extends ParamModelHandler {

        public OverridingSubclass(Context ctx, BeanDescriptionCache cache) {
            super(ctx, cache);
        }

        @Override
        protected Class<ParamModel> getSupportedModelClass() {
            throw new IllegalStateException("forced exception");
        }
    }

    /**
     * Another subclass that does *not* override the method, placed in a
     * different package namespace (conceptually). Used for the inheritance‑
     * behavior test.
     */
    public static class DifferentPackageSubclass extends ParamModelHandler {

        public DifferentPackageSubclass(Context ctx, BeanDescriptionCache cache) {
            super(ctx, cache);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // BeanDescriptionCache is cheap to create and does not depend on external resources.
        beanDescriptionCache = new BeanDescriptionCache(mockContext);
        // Create the handler with the mocked Context and the cache.
        handler = new ParamModelHandler(mockContext, beanDescriptionCache);
    }

    @Test
    void getSupportedModelClass_returnsParamModelClass() {
        // When
        Class<ParamModel> result = handler.getSupportedModelClass();
        // Then
        assertEquals(ParamModel.class, result, "ParamModelHandler should support ParamModel.class");
    }

    @Test
    void getSupportedModelClass_isIdempotent() {
        // Call the method twice on the same instance.
        Class<?> first = handler.getSupportedModelClass();
        Class<?> second = handler.getSupportedModelClass();
        assertSame(first, second, "Multiple invocations should return the identical Class object");
    }

    @Test
    void getSupportedModelClass_consistencyAcrossInstances() {
        // Two independent handlers.
        ParamModelHandler other = new ParamModelHandler(mockContext, new BeanDescriptionCache(mockContext));
        Class<?> classFromFirst = handler.getSupportedModelClass();
        Class<?> classFromSecond = other.getSupportedModelClass();
        assertSame(classFromFirst, classFromSecond, "Different instances must return the same Class reference");
    }

    @Test
    void getSupportedModelClass_fullyQualifiedNameVerification() {
        Class<?> clazz = handler.getSupportedModelClass();
        assertEquals("ch.qos.logback.core.model.ParamModel", clazz.getName(), "Returned class name must match the fully‑qualified ParamModel name");
    }

    @Test
    void getSupportedModelClass_assignabilityCheck() {
        Class<?> returned = handler.getSupportedModelClass();
        // The returned class should be assignable from ParamModel (i.e. they are the same)
        assertTrue(ParamModel.class.isAssignableFrom(returned), "ParamModel.class should be assignable from the returned class");
    }

    @Test
    void getSupportedModelClass_superclassVerification() {
        Class<?> returned = handler.getSupportedModelClass();
        // ParamModel now extends NamedModel, which itself extends Model.
        assertEquals(NamedModel.class, returned.getSuperclass(), "Superclass of the returned class must be ch.qos.logback.core.model.NamedModel");
    }

    @Test
    void getSupportedModelClass_nullInstanceSafety() {
        ParamModelHandler nullHandler = null;
        assertThrows(NullPointerException.class, () -> nullHandler.getSupportedModelClass(), "Calling the method on a null reference should throw NullPointerException");
    }

    @Test
    void getSupportedModelClass_reflectionAccessWithSetAccessible() throws Exception {
        Method method = ParamModelHandler.class.getDeclaredMethod("getSupportedModelClass");
        // bypass Java access checks
        method.setAccessible(true);
        Object result = method.invoke(handler);
        assertEquals(ParamModel.class, result, "Reflection with setAccessible(true) must return ParamModel.class");
    }

    @Test
    void getSupportedModelClass_reflectionIllegalAccess()throws Exception {
        Method method = ParamModelHandler.class.getDeclaredMethod("getSupportedModelClass");
        // Do NOT call setAccessible(true)
        SubclassDifferentPackage subclass = new SubclassDifferentPackage(mockContext, beanDescriptionCache);
        Object result = method.invoke(subclass);
        assertEquals(ParamModel.class, result, "Reflective invocation without setAccessible should still succeed when in the same package");
    }

    @Test
    void getSupportedModelClass_reflectionNoSuchMethod() {
        assertThrows(NoSuchMethodException.class, () -> ParamModelHandler.class.getDeclaredMethod("getSupportedModelClass", String.class), "Requesting a non‑existent method signature must raise NoSuchMethodException");
    }

    @Test
    void getSupportedModelClass_reflectionInvocationTargetException() throws Exception {
        // Subclass that overrides the method to throw an unchecked exception.
        Method method = OverridingSubclass.class.getDeclaredMethod("getSupportedModelClass");
        method.setAccessible(true);
        OverridingSubclass instance = new OverridingSubclass(mockContext, beanDescriptionCache);
        InvocationTargetException ite = assertThrows(InvocationTargetException.class, () -> method.invoke(instance), "Reflective invocation should wrap the thrown exception in InvocationTargetException");
        assertTrue(ite.getTargetException() instanceof IllegalStateException, "The cause of InvocationTargetException must be IllegalStateException");
    }

    @Test
    void getSupportedModelClass_reflectionSecurityManagerRestriction() throws Exception {
        // Install a SecurityManager that denies reflective access.
        SecurityManager original = System.getSecurityManager();
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkPermission(Permission perm) {
                // Allow everything except suppressAccessChecks (used by setAccessible)
                if ("suppressAccessChecks".equals(perm.getName())) {
                    throw new SecurityException("Reflective access denied by test SecurityManager");
                }
            }
        });
        try {
            Method method = ParamModelHandler.class.getDeclaredMethod("getSupportedModelClass");
            // Even after setAccessible(true) the custom SecurityManager should block it.
            assertThrows(SecurityException.class, () -> {
                method.setAccessible(true);
                method.invoke(handler);
            }, "A SecurityManager denying reflective access must cause SecurityException");
        } finally {
            // Restore original SecurityManager to avoid side effects for other tests.
            System.setSecurityManager(original);
        }
    }

    @Test
    void getSupportedModelClass_inheritanceBehavior() {
        // Subclass defined in a *different* package (simulated by a static inner class
        // with a distinct package name via a custom class loader). For simplicity we
        // use a public static subclass that does not override the method.
        DifferentPackageSubclass subclass = new DifferentPackageSubclass(mockContext, beanDescriptionCache);
        Class<?> result = subclass.getSupportedModelClass();
        assertEquals(ParamModel.class, result, "Subclass that does not override should inherit the same behavior");
    }
}