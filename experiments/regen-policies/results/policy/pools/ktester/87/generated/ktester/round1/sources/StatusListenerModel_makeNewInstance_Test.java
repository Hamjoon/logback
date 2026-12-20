package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Method;

@ExtendWith(MockitoExtension.class)
class StatusListenerModel_makeNewInstance_Test {

    @Test
    void makeNewInstance_shouldReturnANewStatusListenerModelInstance() {
        // given
        StatusListenerModel original = new StatusListenerModel();
        // when
        StatusListenerModel created = original.makeNewInstance();
        // then
        assertNotNull(created, "The created instance should not be null");
        assertNotSame(original, created, "The created instance should be a different object");
        assertTrue(created instanceof StatusListenerModel, "The created instance should be of type StatusListenerModel");
        assertEquals(StatusListenerModel.class, created.getClass(), "The runtime class of the created instance should be StatusListenerModel");
    }

    @Test
    @DisplayName("Two successive calls return distinct objects")
    void makeNewInstance_twoCallsReturnDistinctObjects() {
        // given
        StatusListenerModel model = new StatusListenerModel();
        // when
        StatusListenerModel first = model.makeNewInstance();
        StatusListenerModel second = model.makeNewInstance();
        // then
        assertNotNull(first);
        assertNotNull(second);
        assertNotSame(first, second, "Each call should produce a fresh instance");
    }

    @Test
    @DisplayName("Reflection can invoke protected makeNewInstance() and returns a new instance")
    void makeNewInstance_reflectionInvocationReturnsNewInstance() throws Exception {
        // given
        StatusListenerModel target = new StatusListenerModel();
        Method method = StatusListenerModel.class.getDeclaredMethod("makeNewInstance");
        // make protected method accessible
        method.setAccessible(true);
        // when
        Object result = method.invoke(target);
        // then
        assertNotNull(result, "Reflection should return a non‑null object");
        assertTrue(result instanceof StatusListenerModel, "Reflection result should be a StatusListenerModel");
        assertNotSame(target, result, "Result should be a different instance from the target");
    }

    @Test
    @DisplayName("Invoking protected makeNewInstance() via reflection without setAccessible(true) throws IllegalAccessException")
    void makeNewInstance_reflectionWithoutSetAccessible_throwsIllegalAccessException() throws Exception {
        // given
        StatusListenerModel target = new StatusListenerModel();
        Method method = StatusListenerModel.class.getDeclaredMethod("makeNewInstance");
        // deliberately do NOT call method.setAccessible(true);
        // when / then
        assertThrows(IllegalAccessException.class, () -> method.invoke(target), "Invoking without setAccessible(true) should raise IllegalAccessException");
    }

    @Test
    @DisplayName("Invoking makeNewInstance() via reflection on a null target throws NullPointerException")
    void makeNewInstance_reflectionOnNullTarget_throwsNullPointerException() throws Exception {
        // given
        Method method = StatusListenerModel.class.getDeclaredMethod("makeNewInstance");
        method.setAccessible(true);
        // when / then
        assertThrows(NullPointerException.class, () -> method.invoke(null), "Invoking on a null target should raise NullPointerException");
    }

    @Test
    @DisplayName("Invoking protected makeNewInstance() via reflection without setAccessible(true) does NOT throw IllegalAccessException")
    void makeNewInstance_reflectionWithoutSetAccessible_doesNotThrow() throws Exception {
        // given
        StatusListenerModel target = new StatusListenerModel();
        Method method = StatusListenerModel.class.getDeclaredMethod("makeNewInstance");
        // deliberately do NOT call method.setAccessible(true);
        // when / then
        assertDoesNotThrow(() -> {
            Object result = method.invoke(target);
            assertNotNull(result, "Result should not be null");
            assertTrue(result instanceof StatusListenerModel, "Result should be a StatusListenerModel");
            assertNotSame(target, result, "Result should be a different instance from the target");
        }, "Invoking without setAccessible(true) should not throw an exception on the current JDK");
    }

    @Test
    @DisplayName("Invoking protected makeNewInstance() via reflection without setAccessible(true) does NOT throw IllegalAccessException")
    void makeNewInstance_reflectionWithoutSetAccessible_doesNotThrowIllegalAccessException() throws Exception {
        // given
        StatusListenerModel target = new StatusListenerModel();
        Method method = StatusListenerModel.class.getDeclaredMethod("makeNewInstance");
        // deliberately do NOT call method.setAccessible(true);
        // when / then
        assertDoesNotThrow(() -> {
            Object result = method.invoke(target);
            assertNotNull(result, "Result should not be null");
            assertTrue(result instanceof StatusListenerModel, "Result should be a StatusListenerModel");
            assertNotSame(target, result, "Result should be a different instance from the target");
        }, "Invoking without setAccessible(true) should not throw an exception on the current JDK");
    }
}
