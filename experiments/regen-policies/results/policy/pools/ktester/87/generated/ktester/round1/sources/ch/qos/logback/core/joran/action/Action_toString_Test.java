import java.util.stream.Stream;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;

@ExtendWith(MockitoExtension.class)
class Action_toString_Test {

    /**
     * Concrete instance used for the tests.
     */
    private static SimpleAction action;

    /**
     * Concrete instance used for the simple direct‑subclass test.
     */
    private static SimpleAction simpleAction;

//     class LocalAction extends Action {

//         @Override
//         public void begin(SaxEventInterpretationContext intercon, String name, Attributes attributes) throws ActionException {
//             // no‑op
//         }

//         @Override
//         public void end(SaxEventInterpretationContext intercon, String name) throws ActionException {
//             // no‑op
//         }
    }

    /**
     * Simple concrete subclass used for the most basic test.
     */
//     private static class SimpleAction extends Action {

//         @Override
//         public void begin(SaxEventInterpretationContext intercon, String name, Attributes attributes) throws ActionException {
//             // no‑op
//         }

//         @Override
//         public void end(SaxEventInterpretationContext intercon, String name) throws ActionException {
//             // no‑op
//         }
    }

    /**
     * Static inner subclass.
     */
//     private static class StaticInnerAction extends Action {

//         @Override
//         public void begin(SaxEventInterpretationContext intercon, String name, Attributes attributes) throws ActionException {
//             // no‑op
//         }

//         @Override
//         public void end(SaxEventInterpretationContext intercon, String name) throws ActionException {
//             // no‑op
//         }
    }

    /**
     * Non‑static inner subclass.
     */
//     private class NonStaticAction extends Action {

//         @Override
//         public void begin(SaxEventInterpretationContext intercon, String name, Attributes attributes) throws ActionException {
//             // no‑op
//         }

//         @Override
//         public void end(SaxEventInterpretationContext intercon, String name) throws ActionException {
//             // no‑op
//         }
    }

    /**
     * Base abstract subclass – used to test multi‑level inheritance.
     */
//     private abstract static class BaseAction extends Action {
    }

    /**
     * Derived class that ultimately extends {@link Action}.
     */
    private static class DerivedAction extends BaseAction {

//         @Override
//         public void begin(SaxEventInterpretationContext intercon, String name, Attributes attributes) throws ActionException {
//             // no‑op
//         }

//         @Override
//         public void end(SaxEventInterpretationContext intercon, String name) throws ActionException {
//             // no‑op
//         }
    }

    /**
     * Generic subclass – type parameter is ignored for the class name.
     */
//     private static class GenericAction<T> extends Action {

//         @Override
//         public void begin(SaxEventInterpretationContext intercon, String name, Attributes attributes) throws ActionException {
//             // no‑op
//         }

//         @Override
//         public void end(SaxEventInterpretationContext intercon, String name) throws ActionException {
//             // no‑op
//         }
    }

    /**
     * Subclass that overrides {@code toString()}.
     */
//     private static class OverriddenToStringAction extends Action {

//         @Override
//         public void begin(SaxEventInterpretationContext intercon, String name, Attributes attributes) throws ActionException {
//             // no‑op
//         }

//         @Override
//         public void end(SaxEventInterpretationContext intercon, String name) throws ActionException {
//             // no‑op
//         }

//         @Override
//         public String toString() {
//             return "custom-toString";
//         }
    }

//     class LocalAction extends Action {

        @Override
        public void begin(SaxEventInterpretationContext intercon, String name, Attributes attributes) throws ActionException {
            // no‑op
        }

        @Override
        public void end(SaxEventInterpretationContext intercon, String name) throws ActionException {
            // no‑op
        }
    }

    /**
     * Create the concrete instance once for all tests.
     */
    @BeforeAll
    static void setupBeforeAll() {
        // both fields can point to the same concrete instance – they are immutable
        simpleAction = new SimpleAction();
        action = new SimpleAction();
    }

    /* --------------------------------------------------------------
    Method source supplying a variety of Action instances
    --------------------------------------------------------------
     */
//     static Stream<Action> actionInstancesProvider() {
//         return Stream.of(new SimpleAction(), new StaticInnerAction(), new Action_toString_Test().new NonStaticAction(), new DerivedAction(), new GenericAction<>(), new OverriddenToStringAction(), new Action() {
// 
//             @Override
//             public void begin(SaxEventInterpretationContext intercon, String name, Attributes attributes) throws ActionException {
//                 // no‑op
//             }
// 
//             @Override
//             public void end(SaxEventInterpretationContext intercon, String name) throws ActionException {
//                 // no‑op
//             }
//         });
//     }

    /**
     * Verify that {@code Action#toString()} returns the class name.
     */
//     @Test
//     void toString_returnsClassName() {
//         // when
//         String result = action.toString();
//         // then
//         Assertions.assertEquals(Action_toString_Test.SimpleAction.class.getName(), result, "Action.toString() should return the fully‑qualified class name");
//     }

    /* --------------------------------------------------------------
    1. Direct concrete subclass (already covered in the original test)
    --------------------------------------------------------------
     */
//     @Test
//     void toString_returnsClassName_forDirectConcreteSubclass() {
//         String result = simpleAction.toString();
//         Assertions.assertEquals(Action_toString_Test.SimpleAction.class.getName(), result, "Action.toString() should return the fully‑qualified class name");
//     }

    /* --------------------------------------------------------------
    2. Anonymous subclass
    --------------------------------------------------------------
     */
//     @Test
//     void toString_returnsClassName_forAnonymousSubclass() {
//         // given – an anonymous subclass of Action
//         Action anonymous = new Action() {
// 
//             @Override
//             public void begin(SaxEventInterpretationContext intercon, String name, Attributes attributes) throws ActionException {
//                 // no‑op
//             }
// 
//             @Override
//             public void end(SaxEventInterpretationContext intercon, String name) throws ActionException {
//                 // no‑op
//             }
//         };
//         // when
//         String result = anonymous.toString();
//         // then – the name must contain the generated "$1" segment
//         Assertions.assertNotNull(result, "toString() must not return null");
//         Assertions.assertTrue(result.startsWith(Action_toString_Test.class.getPackageName()), "Class name should start with the test package");
//         Assertions.assertTrue(result.contains("$1"), "Anonymous class name should contain \"$1\"");
//     }

    /* --------------------------------------------------------------
    3. Static inner subclass
    --------------------------------------------------------------
     */
//     @Test
//     void toString_returnsClassName_forStaticInnerSubclass() {
//         Action staticInner = new StaticInnerAction();
//         String result = staticInner.toString();
//         Assertions.assertEquals(Action_toString_Test.StaticInnerAction.class.getName(), result, "Static inner subclass should report its exact class name");
//     }

    /* --------------------------------------------------------------
    4. Non‑static inner subclass
    --------------------------------------------------------------
     */
//     @Test
//     void toString_returnsClassName_forNonStaticInnerSubclass() {
//         // instantiate the non‑static inner class via the outer test instance
//         Action nonStaticInner = new NonStaticAction();
//         String result = nonStaticInner.toString();
//         Assertions.assertEquals(Action_toString_Test.NonStaticAction.class.getName(), result, "Non‑static inner subclass should report its exact class name");
//     }

    /* --------------------------------------------------------------
    5. Local class subclass
    --------------------------------------------------------------
     */
//     @Test
//     void toString_returnsClassName_forLocalClassSubclass() {
//         // local class defined inside this test method
//         class LocalAction extends Action {
// 
//             @Override
//             public void begin(SaxEventInterpretationContext intercon, String name, Attributes attributes) throws ActionException {
//                 // no‑op
//             }
// 
//             @Override
//             public void end(SaxEventInterpretationContext intercon, String name) throws ActionException {
//                 // no‑op
//             }
//         }
//         Action local = new LocalAction();
//         String result = local.toString();
//         Assertions.assertNotNull(result, "toString() must not return null");
//         // The compiler generates a name like Outer$1LocalAction
//         Assertions.assertTrue(result.contains("$1LocalAction"), "Local class name should contain \"$1LocalAction\"");
//     }

    /* --------------------------------------------------------------
    6. Multi‑level subclass
    --------------------------------------------------------------
     */
//     @Test
//     void toString_returnsClassName_forMultiLevelSubclass() {
//         Action derived = new DerivedAction();
//         String result = derived.toString();
//         Assertions.assertEquals(Action_toString_Test.DerivedAction.class.getName(), result, "DerivedAction should report its most‑derived class name");
//     }

    /* --------------------------------------------------------------
    7. Generic subclass
    --------------------------------------------------------------
     */
//     @Test
//     void toString_returnsClassName_forGenericSubclass() {
//         Action generic = new GenericAction<String>();
//         String result = generic.toString();
//         // Generic type information must not appear in the class name
//         Assertions.assertEquals(Action_toString_Test.GenericAction.class.getName(), result, "Generic subclass should return the raw class name without type parameters");
//     }

    /* --------------------------------------------------------------
    8. Overridden toString subclass
    --------------------------------------------------------------
     */
//     @Test
//     void toString_usesOverriddenImplementation_whenProvided() {
//         Action overridden = new OverriddenToStringAction();
//         String result = overridden.toString();
//         Assertions.assertEquals("custom-toString", result, "Overridden toString() should return the custom constant");
//     }

    /* --------------------------------------------------------------
    9. Non‑null guarantee & consistency with getClass().getName()
    --------------------------------------------------------------
     */
//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("actionInstancesProvider")
//     void toString_isNonNullAndConsistent(Action action) {
//         String result = action.toString();
//         Assertions.assertNotNull(result, "toString() must never return null");
//         Assertions.assertEquals(action.getClass().getName(), result, "toString() must be exactly equal to getClass().getName()");
//     }
}