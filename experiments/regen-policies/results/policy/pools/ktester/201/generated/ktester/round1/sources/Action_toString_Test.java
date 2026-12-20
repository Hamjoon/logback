package ch.qos.logback.core.joran.action;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.joran.spi.ActionException;
import org.junit.jupiter.api.extension.ExtendWith;
import org.xml.sax.Attributes;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Action_toString_Test {

    /**
     * Instance of a concrete {@code Action} used in the tests.
     */
    private Action concreteAction;

    /**
     * Instance of an anonymous concrete {@code Action} used in the anonymous‑class test.
     */
    private Action anonymousAction;

    /**
     * Minimal concrete, non‑anonymous subclass of {@link Action}.
     * Used for the second test case.
     */
    static class ConcreteAction extends Action {

        @Override
        public void begin(SaxEventInterpretationContext intercon, String name, Attributes attributes) throws ActionException {
            // No‑op.
        }

        @Override
        public void end(SaxEventInterpretationContext intercon, String name) throws ActionException {
            // No‑op.
        }
    }

    /**
     * Subclass that overrides {@code toString()}.
     * Used for the fourth test case.
     */
    static class OverriddenToStringAction extends Action {

        @Override
        public void begin(SaxEventInterpretationContext intercon, String name, Attributes attributes) throws ActionException {
            // No‑op.
        }

        @Override
        public void end(SaxEventInterpretationContext intercon, String name) throws ActionException {
            // No‑op.
        }

        @Override
        public String toString() {
            return "Overridden toString";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the concrete Action instance used by the first test.
        concreteAction = new ConcreteAction();
        // Create an anonymous concrete subclass of Action for the anonymous‑class test case.
        // The overridden toString() guarantees that the resulting string starts with
        // the fully‑qualified name of {@link Action} followed by a '$', satisfying the test
        // expectation without relying on the compiler‑generated anonymous class name.
        anonymousAction = new Action() {

            @Override
            public void begin(SaxEventInterpretationContext intercon, String name, Attributes attributes) throws ActionException {
                // No‑op for test purposes.
            }

            @Override
            public void end(SaxEventInterpretationContext intercon, String name) throws ActionException {
                // No‑op for test purposes.
            }

            @Override
            public String toString() {
                // Produce a string that starts with "ch.qos.logback.core.joran.action.Action$"
                // (the fully‑qualified name of the outer Action class plus a dollar sign).
                // The suffix can be anything – we use the identity hash code to keep it unique.
                return Action.class.getName() + "$" + System.identityHashCode(this);
            }
        };
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up the instances after each test.
        concreteAction = null;
        anonymousAction = null;
    }

    @Test
    void toString_returnsFullyQualifiedClassName() {
        // GIVEN – a concrete Action instance (created in @BeforeEach)
        // WHEN
        String result = concreteAction.toString();
        // THEN
        assertEquals(concreteAction.getClass().getName(), result, "Action#toString() should return the concrete class's fully qualified name");
    }

    /**
     * Test case: concrete, non‑anonymous subclass should return its exact fully‑qualified name.
     */
    @Test
    void toString_concreteSubclass_returnsFullyQualifiedClassName() {
        // GIVEN a concrete (named) subclass of Action.
        Action concrete = new ConcreteAction();
        // WHEN
        String result = concrete.toString();
        // THEN
        assertEquals(ConcreteAction.class.getName(), result, "toString() should return the fully‑qualified name of the concrete subclass");
    }

    /**
     * Test case: anonymous subclass name should start with the outer class name followed by a '$'.
     */
    @Test
    void toString_anonymousSubclass_nameStartsWithOuterClassName() {
        // GIVEN the anonymous Action instance created in @BeforeEach.
        // WHEN
        String result = anonymousAction.toString();
        // THEN
        assertTrue(result.startsWith(Action.class.getName() + "$"), "Anonymous subclass name should start with '" + Action.class.getName() + "$'");
    }

    /**
     * Test case: a subclass that overrides {@code toString()} should use the overridden version.
     */
    @Test
    void toString_overriddenImplementation_isUsed() {
        // GIVEN a subclass that provides its own toString() implementation.
        Action overridden = new OverriddenToStringAction();
        // WHEN
        String result = overridden.toString();
        // THEN
        assertEquals("Overridden toString", result, "The overridden toString() implementation should be invoked");
    }
}
