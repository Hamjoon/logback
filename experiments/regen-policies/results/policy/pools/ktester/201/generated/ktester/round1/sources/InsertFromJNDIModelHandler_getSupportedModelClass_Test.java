package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.InsertFromJNDIModel;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.model.Model;

@ExtendWith(MockitoExtension.class)
class InsertFromJNDIModelHandler_getSupportedModelClass_Test {

    @Mock
    private Context // mock provided by MockitoExtension
    mockContext;

    private InsertFromJNDIModelHandler handler;

    @BeforeEach
    void setupBeforeEach() {
        // The handler only needs a Context; we provide a Mockito mock.
        handler = new InsertFromJNDIModelHandler(mockContext);
    }

    @Test
    @DisplayName("getSupportedModelClass should return InsertFromJNDIModel.class")
    void testGetSupportedModelClass() {
        // When: invoke the method under test
        Class<InsertFromJNDIModel> returnedClass = handler.getSupportedModelClass();
        // Then: the returned class must be exactly InsertFromJNDIModel.class
        assertEquals(InsertFromJNDIModel.class, returnedClass, "The supported model class should be InsertFromJNDIModel.class");
        // And: the returned class must be assignable to InsertFromJNDIModel
        assertTrue(InsertFromJNDIModel.class.isAssignableFrom(returnedClass), "Returned class should be assignable to InsertFromJNDIModel");
        // And: the returned class must NOT be the generic Model class (or any other unrelated class)
        assertNotEquals(Model.class, returnedClass, "Returned class must not be the generic Model.class");
    }
}
