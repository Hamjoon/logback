package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.StatusListenerModel;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Constructor;

@ExtendWith(MockitoExtension.class)
class StatusListenerModelHandler_getSupportedModelClass_Test {

    @Mock
    Context // Mockito will initialise this mock
    mockContext;

    private StatusListenerModelHandler handler;

    @BeforeEach
    void setupBeforeEach() {
        // The handler only needs a Context; we provide the mocked one.
        handler = new StatusListenerModelHandler(mockContext);
    }

    @Test
    void getSupportedModelClass_returnsStatusListenerModelClass() {
        // when
        Class<StatusListenerModel> result = handler.getSupportedModelClass();
        // then
        assertEquals(StatusListenerModel.class, result, "getSupportedModelClass() should return StatusListenerModel.class");
    }

    @Test
    void getSupportedModelClass_isAssignableFromStatusListenerModel() {
        Class<?> returned = handler.getSupportedModelClass();
        assertTrue(StatusListenerModel.class.isAssignableFrom(returned), "Returned class should be assignable to StatusListenerModel");
    }

    @Test
    void getSupportedModelClass_sameInstanceReferenceEquality() {
        Class<?> firstCall = handler.getSupportedModelClass();
        Class<?> secondCall = handler.getSupportedModelClass();
        assertSame(firstCall, secondCall, "Two consecutive calls on the same handler must return the identical Class object");
    }

    @Test
    void getSupportedModelClass_differentInstancesReferenceEquality() {
        // create a second handler instance
        StatusListenerModelHandler anotherHandler = new StatusListenerModelHandler(mockContext);
        Class<?> classFromFirst = handler.getSupportedModelClass();
        Class<?> classFromSecond = anotherHandler.getSupportedModelClass();
        assertSame(classFromFirst, classFromSecond, "Different handler instances must return the same Class object for StatusListenerModel");
    }

    @Test
    void getSupportedModelClass_simpleNameMatches() {
        Class<?> returned = handler.getSupportedModelClass();
        assertEquals("StatusListenerModel", returned.getSimpleName(), "Simple name of the returned class should be \"StatusListenerModel\"");
    }

    @Test
    void getSupportedModelClass_isNeverNull() {
        Class<?> returned = handler.getSupportedModelClass();
        assertNotNull(returned, "getSupportedModelClass() must never return null");
    }

    @Test
    void getSupportedModelClass_isConcreteClassNotInterface() {
        Class<?> returned = handler.getSupportedModelClass();
        assertFalse(returned.isInterface(), "Returned Class should represent a concrete class, not an interface");
    }

    @Test
    void getSupportedModelClass_hasPublicNoArgConstructor() throws NoSuchMethodException {
        Class<?> returned = handler.getSupportedModelClass();
        // Look for a public zero‑argument constructor
        Constructor<?> ctor = returned.getConstructor();
        assertTrue(java.lang.reflect.Modifier.isPublic(ctor.getModifiers()), "Returned Class must have a public no‑argument constructor");
    }
}
