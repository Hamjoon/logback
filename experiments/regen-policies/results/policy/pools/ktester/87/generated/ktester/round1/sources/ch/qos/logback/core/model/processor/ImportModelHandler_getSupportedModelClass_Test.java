import java.lang.reflect.Method;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.ImportModel;

@ExtendWith(MockitoExtension.class)
class ImportModelHandler_getSupportedModelClass_Test {

    private Context context;

//     private ImportModelHandler handler;

    /**
     * Subclass that makes the protected {@code getSupportedModelClass()}
     * method visible for testing.
     */
//     class ExposedImportModelHandler extends ImportModelHandler {

        ExposedImportModelHandler(Context ctx) {
            super(ctx);
        }

//         public Class<ImportModel> exposeSupportedModelClass() {
//             return super.getSupportedModelClass();
//         }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh Context and ImportModelHandler before each test.
        context = new ContextBase();
//         handler = new ImportModelHandler(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly required.
        handler = null;
        context = null;
    }

    @Test
    void testGetSupportedModelClassReturnsImportModelClass() {
        // When
        Class<ImportModel> supportedClass = handler.getSupportedModelClass();
        // Then
        assertEquals(ImportModel.class, supportedClass, "ImportModelHandler should support ImportModel class");
    }

    /**
     * Ensure the method never returns {@code null}.
     */
    @Test
    void testGetSupportedModelClassIsNonNull() {
        // When
        Class<?> result = handler.getSupportedModelClass();
        // Then
        assertNotNull(result, "Returned Class object must not be null");
    }

    /**
     * Confirm that the returned class is assignable to {@link ImportModel}.
     */
    @Test
    void testReturnedClassIsAssignableToImportModel() {
        // When
        Class<?> result = handler.getSupportedModelClass();
        // Then
        assertTrue(ImportModel.class.isAssignableFrom(result), "Returned class should be assignable to ImportModel");
    }

    /**
     * Call the method multiple times on the same instance and verify that
     * each call returns the identical {@link Class} object (reference equality).
     */
    @Test
    void testGetSupportedModelClassIsConsistentAcrossCalls() {
        // When
        Class<?> firstCall = handler.getSupportedModelClass();
        Class<?> secondCall = handler.getSupportedModelClass();
        Class<?> thirdCall = handler.getSupportedModelClass();
        // Then
        assertSame(firstCall, secondCall, "Subsequent calls must return the same Class reference");
        assertSame(firstCall, thirdCall, "All calls must return the same Class reference");
    }

    /**
     * Access the protected method via a test subclass that exposes it publicly.
     */
    @Test
    void testGetSupportedModelClassViaSubclassExposure() {
        // Given – a public subclass exposing the protected method
        ExposedImportModelHandler exposedHandler = new ExposedImportModelHandler(context);
        // When
        Class<ImportModel> result = exposedHandler.exposeSupportedModelClass();
        // Then
        assertEquals(ImportModel.class, result, "Subclass exposure should return ImportModel.class");
    }

    /**
     * Invoke {@code getSupportedModelClass()} via reflection (setAccessible(true))
     * and verify the returned {@link Class} matches {@link ImportModel}.class.
     */
//     @Test
//     void testGetSupportedModelClassViaReflection() throws Exception {
//         // Obtain the protected method object from the class hierarchy
//         Method method = ImportModelHandler.class.getDeclaredMethod("getSupportedModelClass");
//         // bypass protected visibility
//         method.setAccessible(true);
//         // When – invoke on the existing handler instance
//         @SuppressWarnings("unchecked")
//         Class<ImportModel> result = (Class<ImportModel>) method.invoke(handler);
//         // Then
//         assertEquals(ImportModel.class, result, "Reflection invocation should return ImportModel.class");
//     }
}