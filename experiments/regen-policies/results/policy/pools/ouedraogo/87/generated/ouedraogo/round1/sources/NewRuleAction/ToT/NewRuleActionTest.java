package ch.qos.logback.core.joran.action;
import ch.qos.logback.core.joran.spi.ElementSelector;


import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.junit.Before;
import org.junit.After;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 tests for {@link NewRuleAction}.
 *
 * The tests cover:
 * 1. Normal (happy‑path) execution where a rule is added successfully.
 * 2. Missing {@code pattern} attribute.
 * 3. Missing {@code actionClass} attribute.
 * 4. Exception thrown while adding a rule (simulated by making
 *    {@code SaxEventInterpreter#getRuleStore()} throw).
 *
 * No external Logback classes are mocked – only standard JDK and
 * {@code org.xml.sax.Attributes} (which is not part of Logback) are
 * mocked.  All other objects are real instances created through their
 * public constructors.
 */
public class NewRuleActionTest {

    private NewRuleAction action;
    private SaxEventInterpretationContext ec;
    private SaxEventInterpreter interpreter;   // will be a Mockito mock
    private Attributes attributes;             // will be a Mockito mock

    /**
     * Simple in‑memory implementation of Logback's {@code RuleStore}
     * that records the arguments passed to {@code addRule}.
     *
     * The real {@code RuleStore} type is not part of the public API
     * supplied for this kata, therefore we use a concrete class with the
     * same method signature.  The test only needs the method to be
     * callable; the actual type is irrelevant because the call is made
     * via the runtime type returned from the mock {@code SaxEventInterpreter}.
     */
    public static class SimpleRuleStore {
        ElementSelector capturedSelector;
        String capturedActionClass;

        public void addRule(ElementSelector selector, String actionClass) {
            this.capturedSelector = selector;
            this.capturedActionClass = actionClass;
        }
    }

    @Before
    public void setUp() {
        action = new NewRuleAction();

        // Mock the SAX Attributes – only the two attributes used by NewRuleAction are needed.
        attributes = Mockito.mock(Attributes.class);

        // Mock the interpreter; the context itself does not need a real Context.
        interpreter = Mockito.mock(SaxEventInterpreter.class);

        // SaxEventInterpretationContext can be instantiated with a null Context.
        ec = new SaxEventInterpretationContext(null, interpreter);
    }

    @After
    public void tearDown() {
        // Reset mocks to avoid cross‑test interference.
        Mockito.reset(attributes, interpreter);
    }

    /**
     * Happy‑path test: both required attributes are present.
     * Verifies that:
     * <ul>
     *   <li>{@code inError} stays {@code false}</li>
     *   <li>The rule store receives exactly the supplied pattern and action class</li>
     * </ul>
     */
    @Test
    public void testBegin_HappyPath() {
        // arrange
        final String pattern = "myPattern";
        final String actionClass = "java.lang.String";

        Mockito.when(attributes.getValue(Action.PATTERN_ATTRIBUTE)).thenReturn(pattern);
        Mockito.when(attributes.getValue(Action.ACTION_CLASS_ATTRIBUTE)).thenReturn(actionClass);

        SimpleRuleStore ruleStore = new SimpleRuleStore();
        Mockito.when(interpreter.getRuleStore()).thenReturn(ruleStore);

        // act
        action.begin(ec, "newRule", attributes);

        // assert
        assertFalse("inError must be false for a successful rule addition", action.inError);
        assertNotNull("RuleStore should have been called", ruleStore.capturedSelector);
        assertEquals("Pattern stored in selector must match the attribute value",
                pattern, ruleStore.capturedSelector.toString());
        assertEquals("Action class stored must match the attribute value",
                actionClass, ruleStore.capturedActionClass);
    }

    /**
     * Missing {@code pattern} attribute should set {@code inError} to true.
     */
    @Test
    public void testBegin_MissingPattern() {
        // arrange
        Mockito.when(attributes.getValue(Action.PATTERN_ATTRIBUTE)).thenReturn(null);
        Mockito.when(attributes.getValue(Action.ACTION_CLASS_ATTRIBUTE)).thenReturn("java.lang.String");

        // act
        action.begin(ec, "newRule", attributes);

        // assert
        assertTrue("inError must be true when pattern attribute is missing", action.inError);
    }

    /**
     * {@code pattern} attribute containing only whitespace is treated as missing.
     */
    @Test
    public void testBegin_EmptyPattern() {
        // arrange
        Mockito.when(attributes.getValue(Action.PATTERN_ATTRIBUTE)).thenReturn("   \t");
        Mockito.when(attributes.getValue(Action.ACTION_CLASS_ATTRIBUTE)).thenReturn("java.lang.String");

        // act
        action.begin(ec, "newRule", attributes);

        // assert
        assertTrue("inError must be true when pattern attribute is only whitespace", action.inError);
    }

    /**
     * Missing {@code actionClass} attribute should set {@code inError} to true.
     */
    @Test
    public void testBegin_MissingActionClass() {
        // arrange
        Mockito.when(attributes.getValue(Action.PATTERN_ATTRIBUTE)).thenReturn("myPattern");
        Mockito.when(attributes.getValue(Action.ACTION_CLASS_ATTRIBUTE)).thenReturn(null);

        // act
        action.begin(ec, "newRule", attributes);

        // assert
        assertTrue("inError must be true when actionClass attribute is missing", action.inError);
    }

    /**
     * {@code actionClass} attribute containing only whitespace is treated as missing.
     */
    @Test
    public void testBegin_EmptyActionClass() {
        // arrange
        Mockito.when(attributes.getValue(Action.PATTERN_ATTRIBUTE)).thenReturn("myPattern");
        Mockito.when(attributes.getValue(Action.ACTION_CLASS_ATTRIBUTE)).thenReturn("   ");

        // act
        action.begin(ec, "newRule", attributes);

        // assert
        assertTrue("inError must be true when actionClass attribute is only whitespace", action.inError);
    }

    /**
     * Simulate an exception thrown while adding the rule.
     * The exception can arise from the rule store; we emulate it by
     * making {@code SaxEventInterpreter#getRuleStore()} throw.
     */
    @Test
    public void testBegin_RuleStoreThrowsException() {
        // arrange
        final String pattern = "myPattern";
        final String actionClass = "java.lang.String";

        Mockito.when(attributes.getValue(Action.PATTERN_ATTRIBUTE)).thenReturn(pattern);
        Mockito.when(attributes.getValue(Action.ACTION_CLASS_ATTRIBUTE)).thenReturn(actionClass);

        // make the interpreter throw when getRuleStore() is invoked
        Mockito.doThrow(new RuntimeException("simulated rule store failure"))
               .when(interpreter).getRuleStore();

        // act
        action.begin(ec, "newRule", attributes);

        // assert
        assertTrue("inError must be true when an exception occurs while adding the rule", action.inError);
    }

    /**
     * The {@code end} and {@code finish} methods are no‑ops.  The test simply
     * ensures that calling them does not throw any exception.
     */
    @Test
    public void testEndAndFinish_DoNothing() {
        // act & assert – no exception should be thrown
        action.end(ec, "newRule");
        action.finish(ec);
    }
}
