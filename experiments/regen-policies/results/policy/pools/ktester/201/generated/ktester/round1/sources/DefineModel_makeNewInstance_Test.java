package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DefineModel_makeNewInstance_Test {

    /**
     * Simple subclass that makes the protected method publicly accessible.
     */
    private static class TestableDefineModel extends DefineModel {

        @Override
        public DefineModel makeNewInstance() {
            return super.makeNewInstance();
        }
    }

    /**
     * Subclass used to confirm that {@code super.makeNewInstance()} returns a
     * plain {@link DefineModel} and not an instance of the subclass.
     */
    private static class MyDefineModel extends DefineModel {

        public DefineModel callSuperMakeNewInstance() {
            return super.makeNewInstance();
        }
    }

    @Test
    void makeNewInstance_returnsNewDefineModelInstance() {
        // given
        TestableDefineModel original = new TestableDefineModel();
        original.setScopeStr("originalScope");
        // when
        DefineModel newInstance = original.makeNewInstance();
        // then
        assertNotNull(newInstance, "makeNewInstance should not return null");
        assertNotSame(original, newInstance, "makeNewInstance should return a different object instance");
        assertTrue(newInstance instanceof DefineModel, "Returned object must be of type DefineModel");
        // The newly created instance should have default state (no scope set)
        assertNull(newInstance.getScopeStr(), "A freshly created DefineModel should have a null scopeStr");
        // Equality should be based on the default implementation – they should not be equal
        assertNotEquals(original, newInstance, "Two distinct DefineModel instances should not be equal");
    }

    @Test
    void makeNewInstance_multipleCallsReturnDistinctObjects() {
        // given
        TestableDefineModel original = new TestableDefineModel();
        // when
        DefineModel first = original.makeNewInstance();
        DefineModel second = original.makeNewInstance();
        // then
        assertAll(() -> assertNotNull(first, "First instance must not be null"), () -> assertNotNull(second, "Second instance must not be null"), () -> assertNotSame(first, second, "Two calls must produce different objects"), () -> assertNotSame(original, first, "Returned instance must not be the original"), () -> assertNotSame(original, second, "Returned instance must not be the original"));
    }

    @Test
    void makeNewInstance_newInstanceIsIndependentFromOriginal() {
        // given
        TestableDefineModel original = new TestableDefineModel();
        original.setScopeStr("originalScope");
        // when
        DefineModel newInstance = original.makeNewInstance();
        newInstance.setScopeStr("newScope");
        // then
        assertAll(() -> assertEquals("originalScope", original.getScopeStr(), "Original's scopeStr must stay unchanged"), () -> assertEquals("newScope", newInstance.getScopeStr(), "New instance should reflect the value that was set"));
    }

    @Test
    void makeNewInstance_calledFromSubclassReturnsPlainDefineModel() {
        // given
        MyDefineModel subclassInstance = new MyDefineModel();
        // when
        DefineModel result = subclassInstance.callSuperMakeNewInstance();
        // then
        assertAll(() -> assertNotNull(result, "Result must not be null"), () -> assertEquals(DefineModel.class, result.getClass(), "Result class must be exactly DefineModel"), () -> assertFalse(result instanceof MyDefineModel, "Result must not be an instance of the subclass"));
    }
}
