package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.ImplicitModel;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ImplicitModelHandler_getSupportedModelClass_Test {

    private ImplicitModelHandler handler;

    private Context mockContext;

    private BeanDescriptionCache beanDescriptionCache;

    @BeforeEach
    void setupBeforeEach() {
        // Mock the Context because it is only required for construction of the handler
        mockContext = mock(Context.class);
        // BeanDescriptionCache can be instantiated with the mocked Context
        beanDescriptionCache = new BeanDescriptionCache(mockContext);
        // Create the instance under test. The constructor is assumed to be
        // ImplicitModelHandler(Context, BeanDescriptionCache) as used in the original codebase.
        handler = new ImplicitModelHandler(mockContext, beanDescriptionCache);
    }

    @Test
    void getSupportedModelClass_returnsImplicitModelClass() {
        // When: invoke the focal method
        Class<? extends ImplicitModel> result = handler.getSupportedModelClass();
        // Then: the returned class must be exactly ImplicitModel.class
        assertEquals(ImplicitModel.class, result, "getSupportedModelClass() should return ImplicitModel.class");
    }
}
