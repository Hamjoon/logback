import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import java.lang.reflect.InvocationTargetException;
import java.net.URL;
import java.net.URLClassLoader;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MockitoExtension.class)
class Action_toString_Test {

    private TestAction testAction;

//     class LocalAction extends Action {

//         @Override
//         public void begin(InterpretationContext ic, String name, Attributes attributes) {
//         }

//         @Override
//         public void end(InterpretationContext ic, String name) {
//         }
    }

    /**
     * Concrete subclass used for exercising {@code Action#toString()}.
     */
//     private static class TestAction extends Action {

//         @Override
//         public void begin(InterpretationContext ic, String name, Attributes attributes) {
//             // no‑op for test
//         }

//         @Override
//         public void end(InterpretationContext ic, String name) {
//             // no‑op for test
//         }
    }

    /**
     * Concrete subclass that does NOT override {@code toString()}.
     */
//     private static class ConcreteAction extends Action {

//         @Override
//         public void begin(InterpretationContext ic, String name, Attributes attributes) {
//         }

//         @Override
//         public void end(InterpretationContext ic, String name) {
//         }
    }

    /**
     * Subclass that overrides {@code toString()} but delegates to {@code super}.
     */
//     private static class OverridingAction extends Action {

//         @Override
//         public String toString() {
//             // delegate to Action's implementation
//             return super.toString();
//         }

//         @Override
//         public void begin(InterpretationContext ic, String name, Attributes attributes) {
//         }

//         @Override
//         public void end(InterpretationContext ic, String name) {
//         }
    }

    /**
     * Static nested subclass.
     */
//     private static class StaticNestedAction extends Action {

//         @Override
//         public void begin(InterpretationContext ic, String name, Attributes attributes) {
//         }

//         @Override
//         public void end(InterpretationContext ic, String name) {
//         }
    }

    /**
     * Subclass that will be loaded via a custom {@link ClassLoader}.
     */
//     private static class CustomClassLoaderAction extends Action {

//         @Override
//         public void begin(InterpretationContext ic, String name, Attributes attributes) {
//         }

//         @Override
//         public void end(InterpretationContext ic, String name) {
//         }
    }

//     class LocalAction extends Action {

        @Override
        public void begin(InterpretationContext ic, String name, Attributes attributes) {
        }

        @Override
        public void end(InterpretationContext ic, String name) {
        }
    }

    /**
     * Simple non‑static inner class used by a few tests.
     */
    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        testAction = new TestAction();
    }

    @AfterEach
    void teardownAfterEach() {
        // Release reference for GC; not strictly required but keeps symmetry.
        testAction = null;
    }

    @Test
    void toString_returnsFullyQualifiedClassName() {
        // GIVEN – a concrete Action instance (created in @BeforeEach)
        // WHEN
//         String result = testAction.toString();
        // THEN
        assertEquals(Action_toString_Test.TestAction.class.getName(), result, "Action#toString() should return the concrete class's fully qualified name");
    }

//     @Test
//     void concreteSubclass_returnsItsClassName() {
//         // GIVEN
//         Action action = new ConcreteAction();
//         // WHEN
//         String result = action.toString();
//         // THEN
//         assertEquals(Action_toString_Test.ConcreteAction.class.getName(), result, "Concrete subclass should return its fully‑qualified class name");
//     }

    /* -------------------------------------------------------------
    2. Anonymous subclass – class name must contain '$'
    -------------------------------------------------------------
     */
//     @Test
//     void anonymousSubclass_classNameContainsDollar() {
//         // GIVEN – an anonymous Action subclass
//         Action action = new Action() {
// 
//             @Override
//             public void begin(InterpretationContext ic, String name, Attributes attributes) {
//             }
// 
//             @Override
//             public void end(InterpretationContext ic, String name) {
//             }
//         };
//         // WHEN
//         String result = action.toString();
//         // THEN
//         assertTrue(result.contains("$"), "Anonymous subclass name should contain a '$' character");
//     }

//     @Test
//     void overridingSubclass_delegatesToSuper_returnsOwnClassName() {
//         // GIVEN
//         Action action = new OverridingAction();
//         // WHEN
//         String result = action.toString();
//         // THEN
//         assertEquals(Action_toString_Test.OverridingAction.class.getName(), result, "Even when overridden, delegating to super should return the subclass name");
//     }

    /* -------------------------------------------------------------
    4. Deterministic result on successive calls
    -------------------------------------------------------------
     */
//     @Test
//     void toString_isDeterministicAcrossCalls() {
//         // GIVEN
//         Action action = new ConcreteAction();
//         // WHEN
//         String first = action.toString();
//         String second = action.toString();
//         // THEN
//         assertEquals(first, second, "Multiple calls should return identical strings");
//     }

//     @Test
//     void staticNestedSubclass_returnsFullyQualifiedName() {
//         // GIVEN
//         Action action = new StaticNestedAction();
//         // WHEN
//         String result = action.toString();
//         // THEN
//         assertEquals(Action_toString_Test.StaticNestedAction.class.getName(), result, "Static nested subclass should include '$' in its fully‑qualified name");
//         assertTrue(result.contains("$"), "Static nested class name should contain the '$' separator");
//     }

    /* -------------------------------------------------------------
    6. Local (non‑anonymous) class defined inside a test method
    -------------------------------------------------------------
     */
//     @Test
//     void localClass_nameContainsLocalIdentifier() {
//         // GIVEN – a local class inside this test method
//         class LocalAction extends Action {
// 
//             @Override
//             public void begin(InterpretationContext ic, String name, Attributes attributes) {
//             }
// 
//             @Override
//             public void end(InterpretationContext ic, String name) {
//             }
//         }
//         Action action = new LocalAction();
//         // WHEN
//         String result = action.toString();
//         // THEN
//         assertTrue(result.contains("$LocalAction"), "Local class name should contain the '$LocalAction' substring");
//     }

    @Test
    void subclassLoadedByCustomClassLoader_returnsItsOwnClassName() throws ClassNotFoundException, NoSuchMethodException, IllegalAccessException, InvocationTargetException, InstantiationException {
        // GIVEN – a new ClassLoader that loads the same class bytes anew
        URL classUrl = Action_toString_Test.CustomClassLoaderAction.class.getProtectionDomain().getCodeSource().getLocation();
        try (URLClassLoader customLoader = new URLClassLoader(new URL[] { classUrl }, null)) {
            // Load the class via the custom loader
            Class<?> clazz = Class.forName(Action_toString_Test.CustomClassLoaderAction.class.getName(), true, customLoader);
            Object instance = clazz.getDeclaredConstructor().newInstance();
            // WHEN
            String result = (String) clazz.getMethod("toString").invoke(instance);
            // THEN
            assertEquals(clazz.getName(), result, "Class loaded by a custom loader should report its own fully‑qualified name");
        }
    }
}