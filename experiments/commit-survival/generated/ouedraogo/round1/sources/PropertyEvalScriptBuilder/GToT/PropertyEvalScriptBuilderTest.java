package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.conditional.Condition;
import ch.qos.logback.core.joran.conditional.PropertyEvalScriptBuilder;
import ch.qos.logback.core.spi.PropertyContainer;
import org.codehaus.commons.compiler.CompileException;
import org.junit.Test;

import java.lang.reflect.InvocationTargetException;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class PropertyEvalScriptBuilderTest {

    /** Simple {@link PropertyContainer} implementation used in the tests. */
    private static class SimplePropertyContainer implements PropertyContainer {
        private final Map<String, String> map;

        SimplePropertyContainer(Map<String, String> map) {
            this.map = new HashMap<>(map);
        }

        @Override
        public String getProperty(String key) {
            return map.get(key);
        }

        @Override
        public Map<String, String> getCopyOfPropertyMap() {
            return new HashMap<>(map);
        }
    }

    /** Helper that creates a builder with a dummy context already attached. */
    private PropertyEvalScriptBuilder createBuilder(PropertyContainer localContainer) {
        PropertyEvalScriptBuilder builder = new PropertyEvalScriptBuilder(localContainer);
        // ContextBase implements both Context and PropertyContainer – exactly what the
        // generated script class expects as the second argument of setPropertyContainers().
        builder.setContext(new ContextBase());
        return builder;
    }

    /* --------------------------------------------------------------------- *
     *  Basic functional tests – a script that evaluates to a constant boolean *
     * --------------------------------------------------------------------- */

    @Test
    public void testBuild_EvaluateTrueScript_ReturnsTrue() throws Exception {
        PropertyEvalScriptBuilder builder = createBuilder(new SimplePropertyContainer(Collections.emptyMap()));
        Condition condition = builder.build("true");
        assertTrue("The script \"true\" should evaluate to true", condition.evaluate());
    }

    @Test
    public void testBuild_EvaluateFalseScript_ReturnsFalse() throws Exception {
        PropertyEvalScriptBuilder builder = createBuilder(new SimplePropertyContainer(Collections.emptyMap()));
        Condition condition = builder.build("false");
        assertFalse("The script \"false\" should evaluate to false", condition.evaluate());
    }

    /* --------------------------------------------------------------------- *
     *  Property‑based script – uses the PropertyContainer supplied to the    *
     *  builder. The generated class inherits PropertyWrapperForScripts which *
     *  exposes a method `property(String)` that reads from the supplied      *
     *  containers.                                                          *
     * --------------------------------------------------------------------- */

    @Test
    public void testBuild_EvaluateScriptUsingProperty_ReturnsCorrectValue()
            throws Exception {

        Map<String, String> props = new HashMap<>();
        props.put("myBool", "true");
        PropertyContainer local = new SimplePropertyContainer(props);

        PropertyEvalScriptBuilder builder = createBuilder(local);

        // The script reads a property and converts it to boolean.
        String script = "Boolean.parseBoolean(property(\"myBool\"))";
        Condition condition = builder.build(script);

        assertTrue("The script should evaluate to true because myBool='true'", condition.evaluate());

        // Change the property and re‑evaluate with a newly built condition.
        props.put("myBool", "false");
        Condition condition2 = builder.build(script);
        assertFalse("After changing the property the script should evaluate to false",
                condition2.evaluate());
    }

    /* --------------------------------------------------------------------- *
     *  Edge‑case / error handling tests                                      *
     * --------------------------------------------------------------------- */

    @Test(expected = CompileException.class)
    public void testBuild_InvalidScript_ThrowsCompileException() throws Exception {
        PropertyEvalScriptBuilder builder = createBuilder(new SimplePropertyContainer(Collections.emptyMap()));
        // Not valid Java – compilation must fail.
        builder.build("this is not valid java code");
    }

    @Test(expected = CompileException.class)
    public void testBuild_EmptyScript_ThrowsCompileException() throws Exception {
        PropertyEvalScriptBuilder builder = createBuilder(new SimplePropertyContainer(Collections.emptyMap()));
        // The generated method would be `return ;` which is a syntax error.
        builder.build("");
    }

    @Test(expected = CompileException.class)
    public void testBuild_NullScript_ThrowsCompileException() throws Exception {
        PropertyEvalScriptBuilder builder = createBuilder(new SimplePropertyContainer(Collections.emptyMap()));
        // Concatenating null produces the literal "null", which is not a boolean expression.
        builder.build(null);
    }

    /* --------------------------------------------------------------------- *
     *  Verify that the generated class implements the expected interfaces   *
     * --------------------------------------------------------------------- */

    @Test
    public void testBuild_GeneratedClassImplementsCondition() throws Exception {
        PropertyEvalScriptBuilder builder = createBuilder(new SimplePropertyContainer(Collections.emptyMap()));
        Condition condition = builder.build("true");
        // The runtime class should implement Condition (checked by the cast above)
        // and also be assignable to PropertyWrapperForScripts (cannot reference directly
        // because it is package‑private, but we can check the superclass name).
        Class<?> generatedClass = condition.getClass();
        assertTrue("Generated class must implement Condition", Condition.class.isAssignableFrom(generatedClass));
        assertEquals("Superclass should be PropertyWrapperForScripts",
                "ch.qos.logback.core.joran.conditional.PropertyWrapperForScripts",
                generatedClass.getSuperclass().getName());
    }
}
