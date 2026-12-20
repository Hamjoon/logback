package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.ImportModel;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

@ExtendWith(MockitoExtension.class)
class ImportModelHandler_getSupportedModelClass_Test {

    private Context context;

    private ImportModelHandler handler;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh Context and ImportModelHandler before each test
        context = new ContextBase();
        handler = new ImportModelHandler(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly required
        handler = null;
        context = null;
    }

    @Test
    void testGetSupportedModelClass_returnsImportModelClass() {
        // GIVEN the ImportModelHandler is instantiated (handled in @BeforeEach)
        // WHEN the protected method is invoked via the public API (it is protected,
        // but we can call it because the test class is in the same package)
        Class<ImportModel> result = handler.getSupportedModelClass();
        // THEN the returned class should be ImportModel.class
        assertNotNull(result, "The returned class should not be null");
        assertEquals(ImportModel.class, result, "ImportModelHandler should support ImportModel class");
    }

    @Test
    void testGetSupportedModelClass_multipleInstances_returnSameClassObject() {
        // GIVEN two distinct handler instances
        ImportModelHandler handler2 = new ImportModelHandler(new ContextBase());
        // WHEN invoking the method on both
        Class<?> class1 = handler.getSupportedModelClass();
        Class<?> class2 = handler2.getSupportedModelClass();
        // THEN the Class objects must be identical (==) and equal to ImportModel.class
        assertSame(class1, class2, "Both handlers should return the identical Class object");
        assertEquals(ImportModel.class, class1);
    }

    @Test
    void testGetSupportedModelClass_typeCheck_implementsModel() {
        // WHEN the method is called
        Class<?> clazz = handler.getSupportedModelClass();
        // THEN the returned class must implement the Model interface
        assertTrue(Model.class.isAssignableFrom(clazz), "ImportModel class should implement the Model interface");
    }

    @Test
    void testGetSupportedModelClass_typeCheck_simpleName() {
        // WHEN the method is called
        Class<?> clazz = handler.getSupportedModelClass();
        // THEN the simple name must be exactly "ImportModel"
        assertEquals("ImportModel", clazz.getSimpleName(), "The simple name of the returned class should be 'ImportModel'");
    }

    @Test
    void testGetSupportedModelClass_nullSafety() {
        // WHEN the method is called
        Class<?> clazz = handler.getSupportedModelClass();
        // THEN it must never be null
        assertNotNull(clazz, "getSupportedModelClass() must never return null");
    }

    @Test
    void testGetSupportedModelClass_viaReflection_successful() throws Exception {
        // GIVEN the method name
        Method m = ImportModelHandler.class.getDeclaredMethod("getSupportedModelClass");
        // make protected method accessible
        m.setAccessible(true);
        // WHEN invoking via reflection
        @SuppressWarnings("unchecked")
        Class<ImportModel> result = (Class<ImportModel>) m.invoke(handler);
        // THEN we obtain the same class object
        assertEquals(ImportModel.class, result);
    }

    @Test
    void testReflection_NoSuchMethodException() {
        // GIVEN an invalid method name
        assertThrows(NoSuchMethodException.class, () -> {
            ImportModelHandler.class.getDeclaredMethod("nonExistentMethod");
        }, "Requesting a non‑existent method should throw NoSuchMethodException");
    }

    @Test
    void testReflection_IllegalAccessException() throws Exception {
        // GIVEN the protected method without making it accessible
        Method m = ImportModelHandler.class.getDeclaredMethod("getSupportedModelClass");
        // DO NOT call m.setAccessible(true);
        // WHEN invoking it reflectively, we expect IllegalAccessException
        assertThrows(IllegalAccessException.class, () -> {
            m.invoke(handler);
        }, "Invoking a protected method without setAccessible should throw IllegalAccessException");
    }

    @Test
    void testReflection_NullPointerException_onNullInstance() throws Exception {
        // GIVEN the method made accessible
        Method m = ImportModelHandler.class.getDeclaredMethod("getSupportedModelClass");
        m.setAccessible(true);
        // WHEN invoking with a null target, we expect NullPointerException
        assertThrows(NullPointerException.class, () -> {
            m.invoke(null);
        }, "Invoking an instance method with null target should throw NullPointerException");
    }

    @Test
    void testReflection_InvocationTargetException_wrappedRuntimeException() throws Exception {
        // GIVEN an anonymous subclass that throws RuntimeException from the method
        ImportModelHandler faultyHandler = new ImportModelHandler(context) {

            @Override
            protected Class<ImportModel> getSupportedModelClass() {
                throw new RuntimeException("forced");
            }
        };
        Method m = ImportModelHandler.class.getDeclaredMethod("getSupportedModelClass");
        m.setAccessible(true);
        // WHEN invoking, the reflection API wraps the RuntimeException
        InvocationTargetException ite = assertThrows(InvocationTargetException.class, () -> {
            m.invoke(faultyHandler);
        }, "InvocationTargetException should be thrown when the underlying method throws an exception");
        // THEN the cause should be the RuntimeException we threw
        assertTrue(ite.getCause() instanceof RuntimeException);
        assertEquals("forced", ite.getCause().getMessage());
    }
}
