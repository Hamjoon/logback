package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.AppenderRefModel;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.model.Model;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

@ExtendWith(MockitoExtension.class)
class AppenderRefModelHandler_getSupportedModelClass_Test {

    @Mock
    private Context // mock provided by MockitoExtension
    mockContext;

    private AppenderRefModelHandler handler;

    @BeforeEach
    void setupBeforeEach() {
        // The handler only needs a Context; the mock is sufficient.
        handler = new AppenderRefModelHandler(mockContext);
    }

    @Test
    void getSupportedModelClass_returnsAppenderRefModelClass() {
        // When
        Class<? extends AppenderRefModel> result = handler.getSupportedModelClass();
        // Then
        assertNotNull(result, "Supported model class should not be null");
        assertEquals(AppenderRefModel.class, result, "getSupportedModelClass() must return AppenderRefModel.class");
    }

    @Test
    void getSupportedModelClass_isAssignableToAppenderRefModel() {
        Class<? extends AppenderRefModel> result = handler.getSupportedModelClass();
        assertTrue(AppenderRefModel.class.isAssignableFrom(result), "Returned class should be assignable to AppenderRefModel");
    }

    @Test
    void getSupportedModelClass_identityAcrossCalls() {
        Class<? extends AppenderRefModel> first = handler.getSupportedModelClass();
        Class<? extends AppenderRefModel> second = handler.getSupportedModelClass();
        assertSame(first, second, "Consecutive calls must return the identical Class instance");
    }

    @Test
    void getSupportedModelClass_neverReturnsNull() {
        assertNotNull(handler.getSupportedModelClass(), "getSupportedModelClass() must never return null under normal circumstances");
    }

    @Test
    void getSupportedModelClass_ignoresInErrorFlag() throws Exception {
        // Force the package‑private 'inError' flag to true via reflection
        Field inErrorField = AppenderRefModelHandler.class.getDeclaredField("inError");
        inErrorField.setAccessible(true);
        inErrorField.setBoolean(handler, true);
        // The method should still return the correct class
        Class<? extends AppenderRefModel> result = handler.getSupportedModelClass();
        assertEquals(AppenderRefModel.class, result, "Even when inError is true, getSupportedModelClass() must return AppenderRefModel.class");
    }

    @Test
    void getSupportedModelClass_concurrentCalls_returnIdenticalClass() throws Exception {
        final int THREAD_COUNT = 20;
        ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT);
        CountDownLatch readyLatch = new CountDownLatch(THREAD_COUNT);
        CountDownLatch startLatch = new CountDownLatch(1);
        List<Future<Class<? extends AppenderRefModel>>> futures = new ArrayList<>();
        for (int i = 0; i < THREAD_COUNT; i++) {
            futures.add(executor.submit(() -> {
                // signal that this thread is ready
                readyLatch.countDown();
                // wait for the go‑signal
                startLatch.await();
                return handler.getSupportedModelClass();
            }));
        }
        // Wait until all threads are ready
        readyLatch.await();
        // Release them all at once
        startLatch.countDown();
        // Collect results
        Class<? extends AppenderRefModel> first = null;
        for (Future<Class<? extends AppenderRefModel>> f : futures) {
            Class<? extends AppenderRefModel> cls = f.get(5, TimeUnit.SECONDS);
            if (first == null) {
                first = cls;
            } else {
                assertSame(first, cls, "All concurrent invocations must return the identical Class instance");
            }
        }
        executor.shutdownNow();
    }

    @Test
    void getSupportedModelClass_subclassInheritance_returnsAppenderRefModelClass() {
        // Anonymous subclass that does NOT override getSupportedModelClass()
        AppenderRefModelHandler subclassHandler = new AppenderRefModelHandler(mockContext) {
        };
        Class<? extends AppenderRefModel> result = subclassHandler.getSupportedModelClass();
        assertEquals(AppenderRefModel.class, result, "Subclass inheriting the method should still return AppenderRefModel.class");
    }

    @Test
    void getSupportedModelClass_notOtherModelClass() {
        Class<? extends AppenderRefModel> result = handler.getSupportedModelClass();
        assertNotEquals(Model.class, result, "Returned class must not be equal to an unrelated model class (Model.class)");
    }
}
