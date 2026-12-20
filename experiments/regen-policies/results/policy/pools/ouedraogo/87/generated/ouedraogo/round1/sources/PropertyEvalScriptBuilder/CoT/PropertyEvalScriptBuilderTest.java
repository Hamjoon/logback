package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.conditional.Condition;
import ch.qos.logback.core.joran.conditional.PropertyEvalScriptBuilder;
import ch.qos.logback.core.spi.PropertyContainer;
import org.codehaus.commons.compiler.CompileException;
import org.junit.Test;

import java.lang.reflect.InvocationTargetException;

import static org.junit.Assert.*;

public class PropertyEvalScriptBuilderTest {

    /**
     * Helper method that creates a builder with a fresh PropertyContainer
     * and a fresh Context (both are instances of ContextBase which implements
     * PropertyContainer and Context).
     */
    private PropertyEvalScriptBuilder createBuilder() {
        PropertyContainer localContainer = new ContextBase();
        PropertyEvalScriptBuilder builder = new PropertyEvalScriptBuilder(localContainer);
        // set a non‑null context so that the second argument of setPropertyContainers is valid
        builder.setContext(new ContextBase());
        return builder;
    }

    /* ---------------------------------------------------------------------- */
    /*  Public method list (extracted from the class under test)               */
    /* ---------------------------------------------------------------------- */
    // public PropertyEvalScriptBuilder(PropertyContainer localPropContainer)
    // public Condition build(String script) throws IllegalAccessException,
    //        CompileException, InstantiationException, SecurityException,
    //        NoSuchMethodException, IllegalArgumentException,
    //        InvocationTargetException

    /* ---------------------------------------------------------------------- */
    /*  Basic functionality tests                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testBuild_simpleTrueScript_returnsTrueCondition() throws Exception {
        PropertyEvalScriptBuilder builder = createBuilder();

        Condition condition = builder.build("true");

        assertNotNull("Condition should not be null", condition);
        assertTrue("Condition.evaluate() must return true for script \"true\"", condition.evaluate());
    }

    @Test
    public void testBuild_simpleFalseScript_returnsFalseCondition() throws Exception {
        PropertyEvalScriptBuilder builder = createBuilder();

        Condition condition = builder.build("false");

        assertNotNull("Condition should not be null", condition);
        assertFalse("Condition.evaluate() must return false for script \"false\"", condition.evaluate());
    }

    @Test
    public void testBuild_scriptUsesPropertyContainer_returnsCorrectResult() throws Exception {
        // Arrange: a container with a known substitution property
        ContextBase localContainer = new ContextBase();
        localContainer.addSubstitutionProperty("myKey", "myValue");

        PropertyEvalScriptBuilder builder = new PropertyEvalScriptBuilder(localContainer);
        builder.setContext(new ContextBase());

        // The generated script calls getProperty (inherited from PropertyWrapperForScripts)
        // and checks the value we just added.
        String script = "getProperty(\"myKey\").equals(\"myValue\")";

        // Act
        Condition condition = builder.build(script);

        // Assert
        assertNotNull("Condition should not be null", condition);
        assertTrue("Condition.evaluate() must be true when the property matches", condition.evaluate());
    }

    /* ---------------------------------------------------------------------- */
    /*  Edge‑case and exception handling tests                               */
    /* ---------------------------------------------------------------------- */

    @Test(expected = CompileException.class)
    public void testBuild_nullScript_throwsCompileException() throws Exception {
        PropertyEvalScriptBuilder builder = createBuilder();
        // Passing null leads to the string "null" being inserted into the generated source,
        // which is not a valid boolean expression and therefore causes a CompileException.
        builder.build(null);
    }

    @Test(expected = CompileException.class)
    public void testBuild_emptyScript_throwsCompileException() throws Exception {
        PropertyEvalScriptBuilder builder = createBuilder();
        // An empty script results in "return ;" which is syntactically invalid.
        builder.build("");
    }

    @Test(expected = CompileException.class)
    public void testBuild_invalidSyntaxScript_throwsCompileException() throws Exception {
        PropertyEvalScriptBuilder builder = createBuilder();
        // "tru" is not a valid Java boolean literal – compilation must fail.
        builder.build("tru");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testBuild_scriptWithNonBooleanResult_throwsIllegalArgumentException() throws Exception {
        PropertyEvalScriptBuilder builder = createBuilder();
        // The script returns an integer; the generated method expects a boolean,
        // causing a compile‑time type error that Janino reports as IllegalArgumentException.
        builder.build("1");
    }

    @Test
    public void testBuild_scriptCausingRuntimeException_propagatesInvocationTargetException()
            throws Exception {
        PropertyEvalScriptBuilder builder = createBuilder();

        // This script will throw a NullPointerException at runtime because we call a method on null.
        String script = "((String) null).length() == 0";

        try {
            Condition condition = builder.build(script);
            condition.evaluate(); // this should trigger the NPE
            fail("Expected an InvocationTargetException wrapping a NullPointerException");
        } catch (InvocationTargetException e) {
            // Janino wraps runtime exceptions in InvocationTargetException when invoking the generated method.
            assertTrue(e.getCause() instanceof NullPointerException);
        } catch (Exception e) {
            // Any other exception type means the test failed.
            fail("Unexpected exception type: " + e);
        }
    }
}
