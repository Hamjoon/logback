package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.SiftModel;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.security.Permission;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.ReflectPermission;

@ExtendWith(MockitoExtension.class)
class SiftModelHandler_getSupportedModelClass_Test {

    @Mock
    Context // mocked dependency for the handler
    mockContext;

    // instance under test
    private SiftModelHandler handler;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh handler for each test using the mocked Context
        handler = new SiftModelHandler(mockContext);
    }

    @Test
    void getSupportedModelClass_returnsSiftModelClass() {
        Class<SiftModel> result = handler.getSupportedModelClass();
        assertEquals(SiftModel.class, result, "getSupportedModelClass() should return SiftModel.class");
    }

    @Test
    void getSupportedModelClass_isDeterministic() {
        Class<?> first = handler.getSupportedModelClass();
        Class<?> second = handler.getSupportedModelClass();
        assertSame(first, second, "Subsequent calls must return the same Class instance");
    }

    @Test
    void getSupportedModelClass_isNotUnrelatedClass() {
        Class<?> returned = handler.getSupportedModelClass();
        assertFalse(AppenderModel.class.isAssignableFrom(returned), "Returned class must not be assignable from AppenderModel");
    }

    @Test
    void getSupportedModelClass_isConcreteNonAbstract() {
        Class<?> clazz = handler.getSupportedModelClass();
        assertFalse(Modifier.isAbstract(clazz.getModifiers()), "Returned class must be concrete (non‑abstract)");
    }

    @Test
    void getSupportedModelClass_isNotInterface() {
        Class<?> clazz = handler.getSupportedModelClass();
        assertFalse(clazz.isInterface(), "Returned class must not be an interface");
    }

    @Test
    void getSupportedModelClass_isSubclassOfModel() {
        Class<?> clazz = handler.getSupportedModelClass();
        assertTrue(Model.class.isAssignableFrom(clazz), "Returned class must extend ch.qos.logback.core.model.Model");
    }

    @Test
    void getSupportedModelClass_isExactlySiftModel() {
        Class<?> clazz = handler.getSupportedModelClass();
        assertEquals(SiftModel.class, clazz, "Returned class must be exactly ch.qos.logback.core.model.SiftModel");
    }

    @Test
    void getSupportedModelClass_sameAcrossDifferentHandlers() {
        Context ctx1 = mock(Context.class);
        Context ctx2 = mock(Context.class);
        SiftModelHandler h1 = new SiftModelHandler(ctx1);
        SiftModelHandler h2 = new SiftModelHandler(ctx2);
        Class<?> c1 = h1.getSupportedModelClass();
        Class<?> c2 = h2.getSupportedModelClass();
        assertSame(c1, c2, "Different handler instances must return the same Class object");
    }

    @Test
    void getSupportedModelClass_concurrentInvocationsReturnSameInstance() throws Exception {
        final int THREAD_COUNT = 10;
        ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT);
        CountDownLatch startLatch = new CountDownLatch(1);
        List<Future<Class<?>>> futures = new ArrayList<>();
        for (int i = 0; i < THREAD_COUNT; i++) {
            futures.add(executor.submit(() -> {
                startLatch.await();
                return handler.getSupportedModelClass();
            }));
        }
        startLatch.countDown();
        Class<?> first = futures.get(0).get();
        for (Future<Class<?>> f : futures) {
            assertSame(first, f.get(), "All concurrent invocations must return the same Class instance");
        }
        executor.shutdownNow();
    }

    @Test
    void reflection_methodIsProtected() throws Exception {
        Method method = SiftModelHandler.class.getDeclaredMethod("getSupportedModelClass");
        int mods = method.getModifiers();
        assertTrue(Modifier.isProtected(mods), "Method getSupportedModelClass() should be protected");
    }

    @Test
    void reflection_invokeWithAccessibleTrueReturnsSiftModel() throws Exception {
        Method method = SiftModelHandler.class.getDeclaredMethod("getSupportedModelClass");
        method.setAccessible(true);
        @SuppressWarnings("unchecked")
        Class<SiftModel> result = (Class<SiftModel>) method.invoke(handler);
        assertEquals(SiftModel.class, result, "Reflective invocation should return SiftModel.class");
    }

    @Test
    void reflection_invokeWithoutSetAccessible_throwsIllegalAccessException() throws Exception {
        Method method = SiftModelHandler.class.getDeclaredMethod("getSupportedModelClass");
        // Do NOT call setAccessible(true)
        assertThrows(IllegalAccessException.class, () -> method.invoke(handler), "Invoking protected method without setAccessible should throw IllegalAccessException");
    }

    @Test
    void reflection_invokeWithNullTarget_throwsNullPointerException() throws Exception {
        Method method = SiftModelHandler.class.getDeclaredMethod("getSupportedModelClass");
        method.setAccessible(true);
        assertThrows(NullPointerException.class, () -> method.invoke(null), "Invoking an instance method with null target should throw NullPointerException");
    }

    @Test
    void reflection_invokeWithIncompatibleTarget_throwsIllegalArgumentException() throws Exception {
        Method method = SiftModelHandler.class.getDeclaredMethod("getSupportedModelClass");
        method.setAccessible(true);
        assertThrows(IllegalArgumentException.class, () -> method.invoke("not a SiftModelHandler instance"), "Invoking with an incompatible target should throw IllegalArgumentException");
    }

    @Test
    void reflection_withSecurityManagerDeniesAccess_throwsSecurityException() throws Exception {
        // Preserve the original security manager
        SecurityManager originalSm = System.getSecurityManager();
        try {
            // Attempt to install a restrictive security manager.
            // On JDKs where the security manager is disabled this call throws
            // UnsupportedOperationException – we treat that as an acceptable outcome.
            try {
                System.setSecurityManager(new SecurityManager() {

                    @Override
                    public void checkPermission(Permission perm) {
                        if (perm instanceof ReflectPermission && "suppressAccessChecks".equals(perm.getName())) {
                            throw new SecurityException("Reflective access denied by test SecurityManager");
                        }
                    }
                });
            } catch (UnsupportedOperationException ignored) {
                // SecurityManager not supported on this JDK – skip the rest of the test.
                Assumptions.assumeTrue(false, "SecurityManager not supported on this runtime");
                return;
            }
            Method method = SiftModelHandler.class.getDeclaredMethod("getSupportedModelClass");
            // Attempt to make it accessible – should trigger SecurityException
            assertThrows(SecurityException.class, () -> method.setAccessible(true), "Setting accessible should be blocked by the custom SecurityManager");
        } finally {
            // Restore original security manager
            System.setSecurityManager(originalSm);
        }
    }

    @Test
    void reflection_invokeWithoutSetAccessible_doesNotThrow() throws Exception {
        Method method = SiftModelHandler.class.getDeclaredMethod("getSupportedModelClass");
        // No setAccessible call – the method is protected and the test class is in the same package,
        // so the invocation should succeed.
        @SuppressWarnings("unchecked")
        Class<SiftModel> result = (Class<SiftModel>) method.invoke(handler);
        assertEquals(SiftModel.class, result, "Invoking protected method without setAccessible should succeed and return SiftModel.class");
    }
}
