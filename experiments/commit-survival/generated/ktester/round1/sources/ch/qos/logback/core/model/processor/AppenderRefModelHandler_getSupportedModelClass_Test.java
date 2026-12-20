package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.AppenderRefModel;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

@ExtendWith(MockitoExtension.class)
class AppenderRefModelHandler_getSupportedModelClass_Test {

    /**
     * The handler under test.
     */
    private AppenderRefModelHandler handler;

    /**
     * Mocked Context required by the handler's constructor.
     */
    @Mock
    private Context mockContext;

    @BeforeEach
    void setupBeforeEach() {
        // The handler only needs a Context; a Mockito mock is sufficient.
        handler = new AppenderRefModelHandler(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the reference to help GC; not strictly required but keeps the pattern clear.
        handler = null;
    }

    @Test
    void getSupportedModelClass_returnsAppenderRefModelClass() {
        // WHEN
        Class<? extends AppenderRefModel> result = handler.getSupportedModelClass();
        // THEN
        assertNotNull(result, "The returned class should not be null");
        assertEquals(AppenderRefModel.class, result, "getSupportedModelClass() must return AppenderRefModel.class");
    }

    @Test
    void getSupportedModelClass_isAssignableToAppenderRefModel() {
        // WHEN
        Class<? extends AppenderRefModel> result = handler.getSupportedModelClass();
        // THEN
        assertTrue(AppenderRefModel.class.isAssignableFrom(result), "Returned class should be assignable to AppenderRefModel");
    }

    @Test
    void getSupportedModelClass_returnsSameClassObjectOnRepeatedCalls() {
        // WHEN
        Class<? extends AppenderRefModel> first = handler.getSupportedModelClass();
        Class<? extends AppenderRefModel> second = handler.getSupportedModelClass();
        // THEN
        assertSame(first, second, "Multiple invocations must return the identical Class object (reference equality)");
    }

    @Test
    void getSupportedModelClass_ignoresInErrorFlag() throws Exception {
        // GIVEN: manipulate the package‑private field `inError`
        // direct access because test resides in the same package
        handler.inError = true;
        // WHEN
        Class<? extends AppenderRefModel> result = handler.getSupportedModelClass();
        // THEN
        assertEquals(AppenderRefModel.class, result, "The inError flag must not affect the returned class");
    }

    @Test
    void getSupportedModelClass_multipleInstancesReturnSameClass() {
        // GIVEN: two independent handler instances
        AppenderRefModelHandler handler1 = new AppenderRefModelHandler(mockContext);
        AppenderRefModelHandler handler2 = new AppenderRefModelHandler(mockContext);
        // WHEN
        Class<? extends AppenderRefModel> class1 = handler1.getSupportedModelClass();
        Class<? extends AppenderRefModel> class2 = handler2.getSupportedModelClass();
        // THEN
        assertEquals(AppenderRefModel.class, class1);
        assertEquals(AppenderRefModel.class, class2);
        assertSame(class1, class2, "Both instances must return the same Class object");
    }

    @Test
    void getSupportedModelClass_threadSafety() throws Exception {
        // GIVEN
        int threadCount = 10;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        List<Callable<Class<?>>> tasks = new ArrayList<>();
        for (int i = 0; i < threadCount; i++) {
            tasks.add(() -> handler.getSupportedModelClass());
        }
        // WHEN
        List<Future<Class<?>>> futures = executor.invokeAll(tasks);
        executor.shutdown();
        assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS), "Executor did not terminate in time");
        // THEN
        Class<?> firstResult = null;
        for (Future<Class<?>> future : futures) {
            // rethrow any exception as test failure
            Class<?> cls = future.get();
            assertNotNull(cls, "Result from thread must not be null");
            if (firstResult == null) {
                firstResult = cls;
                assertEquals(AppenderRefModel.class, firstResult);
            } else {
                assertSame(firstResult, cls, "All threads must receive the identical Class object");
            }
        }
    }

    @Test
    void getSupportedModelClass_viaReflection() throws Exception {
        // GIVEN
        Method method = AppenderRefModelHandler.class.getDeclaredMethod("getSupportedModelClass");
        method.setAccessible(true);
        // WHEN
        @SuppressWarnings("unchecked")
        Class<? extends AppenderRefModel> result = (Class<? extends AppenderRefModel>) method.invoke(handler);
        // THEN
        assertEquals(AppenderRefModel.class, result, "Reflective invocation must return AppenderRefModel.class");
    }

    @Test
    void getSupportedModelClass_notStringClass() {
        // WHEN
        Class<? extends AppenderRefModel> result = handler.getSupportedModelClass();
        // THEN
        assertNotEquals(String.class, result, "Returned class must not be java.lang.String");
    }
}
