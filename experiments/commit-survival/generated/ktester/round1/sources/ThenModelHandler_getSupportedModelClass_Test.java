package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.conditional.ThenModel;
import org.junit.jupiter.api.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.model.conditional.IfModel;
import org.junit.jupiter.api.extension.ExtendWith;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.Objects;

@ExtendWith(MockitoExtension.class)
class ThenModelHandler_getSupportedModelClass_Test {

    @Mock
    private Context // mocked dependency for the handler constructor
    mockContext;

    // instance under test
    private ThenModelHandler handler;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh handler for each test using the mocked Context
        handler = new ThenModelHandler(mockContext);
    }

    @Test
    void getSupportedModelClass_returnsThenModelClass() {
        // Given: a freshly created ThenModelHandler (handled in @BeforeEach)
        // When: we query the supported model class
        Class<ThenModel> supported = handler.getSupportedModelClass();
        // Then: it must be the ThenModel class
        assertEquals(ThenModel.class, supported, "ThenModelHandler should support ThenModel.class");
    }

    @Test
    void getSupportedModelClass_isNotNull() {
        // Verify that the method never returns null
        assertNotNull(handler.getSupportedModelClass(), "Supported model class must not be null");
    }

    @Test
    void getSupportedModelClass_isAssignableFromThenModel() {
        // Check assignability (should be true for the exact class)
        Class<?> returned = handler.getSupportedModelClass();
        assertTrue(ThenModel.class.isAssignableFrom(returned), "Returned class should be assignable to ThenModel");
    }

    @Test
    void getSupportedModelClass_returnsSameInstanceOnRepeatedCalls() {
        // The same Class object should be returned each time (identity equality)
        Class<?> first = handler.getSupportedModelClass();
        Class<?> second = handler.getSupportedModelClass();
        assertSame(first, second, "Repeated calls must return the identical Class instance");
    }

    @Test
    void getSupportedModelClass_isDifferentFromIfModelClass() {
        // Ensure we are not mistakenly returning an unrelated model type
        assertNotEquals(IfModel.class, handler.getSupportedModelClass(), "ThenModelHandler must not claim support for IfModel");
    }

    @Test
    void getSupportedModelClass_isPublic() {
        // Verify that the returned Class object represents a public class
        Class<?> clazz = handler.getSupportedModelClass();
        assertTrue(Modifier.isPublic(clazz.getModifiers()), "Returned class should be public");
    }

    @Test
    void getSupportedModelClass_doesNotThrowException() {
        // The method should execute without throwing any exception
        assertDoesNotThrow(() -> handler.getSupportedModelClass(), "Calling getSupportedModelClass() must not throw");
    }

    @Test
    void getSupportedModelClass_hasNoSideEffectsOnHandlerState() throws IllegalAccessException {
        // Capture a snapshot of all fields before the call
        Field[] fields = ThenModelHandler.class.getDeclaredFields();
        Object[] beforeValues = new Object[fields.length];
        for (int i = 0; i < fields.length; i++) {
            fields[i].setAccessible(true);
            beforeValues[i] = fields[i].get(handler);
        }
        // Invoke the method under test
        handler.getSupportedModelClass();
        // Capture field values after the call and compare
        for (int i = 0; i < fields.length; i++) {
            Object after = fields[i].get(handler);
            assertEquals(beforeValues[i], after, String.format("Field '%s' changed after getSupportedModelClass()", fields[i].getName()));
        }
    }
}
