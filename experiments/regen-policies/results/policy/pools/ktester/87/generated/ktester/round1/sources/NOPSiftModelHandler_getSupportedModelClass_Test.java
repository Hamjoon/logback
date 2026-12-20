package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.model.SiftModel;

@ExtendWith(MockitoExtension.class)
class NOPSiftModelHandler_getSupportedModelClass_Test {

    @Mock
    private Context // mocked dependency
    mockContext;

    // instance under test
    private NOPSiftModelHandler handler;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh handler for each test using the mocked Context
        handler = new NOPSiftModelHandler(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly required but keeps the pattern consistent
        handler = null;
    }

    @Test
    void getSupportedModelClass_returnsSiftModelClass() {
        // When
        Class<SiftModel> supportedClass = handler.getSupportedModelClass();
        // Then
        assertEquals(SiftModel.class, supportedClass, "NOPSiftModelHandler should report SiftModel.class as the supported model class");
    }

    @Test
    @DisplayName("Multiple instances return the identical Class object")
    void getSupportedModelClass_multipleInstances() {
        // Create a second handler instance
        NOPSiftModelHandler anotherHandler = new NOPSiftModelHandler(mockContext);
        // When
        Class<SiftModel> classFromFirst = handler.getSupportedModelClass();
        Class<SiftModel> classFromSecond = anotherHandler.getSupportedModelClass();
        // Then – reference equality (same Class object)
        assertSame(classFromFirst, classFromSecond, "Both handler instances should return the same Class object for SiftModel");
    }

    @Test
    @DisplayName("getSupportedModelClass() never returns null")
    void getSupportedModelClass_notNull() {
        // When
        Class<?> result = handler.getSupportedModelClass();
        // Then
        assertNotNull(result, "The supported model class must never be null");
    }

    @Test
    @DisplayName("Returned class is assignable from SiftModel")
    void getSupportedModelClass_assignableCheck() {
        // When
        Class<?> returnedClass = handler.getSupportedModelClass();
        // Then
        assertTrue(SiftModel.class.isAssignableFrom(returnedClass), "Returned class should be assignable from SiftModel");
    }

    @Test
    @DisplayName("Returned class has the expected fully‑qualified name")
    void getSupportedModelClass_className() {
        // When
        Class<?> returnedClass = handler.getSupportedModelClass();
        // Then
        assertEquals("ch.qos.logback.core.model.SiftModel", returnedClass.getName(), "Fully‑qualified class name should match the expected SiftModel class name");
    }
}
