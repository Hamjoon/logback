package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.conditional.Condition;
import org.codehaus.commons.compiler.CompileException;
import org.junit.Test;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class PropertyEvalScriptBuilderTest {

    /**
     * Very small {@link PropertyContainer} implementation that stores properties in a mutable map.
     */
    private static class SimplePropertyContainer implements PropertyContainer {
        private final Map<String, String> map = new HashMap<>();

        void setProperty(String key, String value) {
            map.put(key, value);
        }

        @Override
        public String getProperty(String key) {
            return map.get(key);
        }

        @Override
        public Map<String, String> getCopyOfPropertyMap() {
            return Collections.unmodifiableMap(new HashMap<>(map));
        }
    }

    /**
     * Creates a dummy {@link Context} implementation using a dynamic proxy.
     * The proxy also implements {@link PropertyContainer} because the generated
     * script class expects the second argument of {@code setPropertyContainers}
     * to be a {@code PropertyContainer}.
     */
    private static Context createDummyContext() {
        InvocationHandler handler = new InvocationHandler() {
            @Override
            public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
                // Minimal behaviour required for the test – return null or empty map.
                String name = method.getName();
                if ("getProperty".equals(name)) {
                    return null;
                }
                if ("getCopyOfPropertyMap".equals(name)) {
                    return Collections.emptyMap();
                }
                // For any other method (e.g., Context API methods) return a sensible default.
                Class<?> retType = method.getReturnType();
                if (retType.isPrimitive()) {
                    if (retType == boolean.class) return false;
                    if (retType == int.class) return 0;
                    if (retType == long.class) return 0L;
                    if (retType == double.class) return 0.0;
                    if (retType == float.class) return 0f;
                    if (retType == short.class) return (short) 0;
                    if (retType == byte.class) return (byte) 0;
                    if (retType == char.class) return '\0';
                }
                return null;
            }
        };

        // The proxy implements both Context and PropertyContainer.
        return (Context) Proxy.newProxyInstance(
                Context.class.getClassLoader(),
                new Class[]{Context.class, PropertyContainer.class},
                handler);
    }

    /**
     * Helper that prepares a {@link PropertyEvalScriptBuilder} with a dummy context.
     */
    private PropertyEvalScriptBuilder builderWithContext(PropertyContainer local) {
        PropertyEvalScriptBuilder builder = new PropertyEvalScriptBuilder(local);
        builder.setContext(createDummyContext());
        return builder;
    }

    /** --------------------------------------------------------------------- **/
    /** 1. Happy‑path: a trivial script that always evaluates to true.          **/
    /** --------------------------------------------------------------------- **/
    @Test
    public void build_simpleTrueScript_evaluatesTrue()
            throws Exception {

        PropertyContainer dummyLocal = new SimplePropertyContainer();
        PropertyEvalScriptBuilder builder = builderWithContext(dummyLocal);

        Condition condition = builder.build("true");
        assertNotNull("Condition instance must not be null", condition);
        assertTrue("The script \"true\" should evaluate to true", condition.evaluate());
    }

    /** --------------------------------------------------------------------- **/
    /** 2. Script that reads a property from the supplied PropertyContainer.   **/
    /** --------------------------------------------------------------------- **/
    @Test
    public void build_scriptUsingPropertyContainer_evaluatesCorrectly()
            throws Exception {

        SimplePropertyContainer local = new SimplePropertyContainer();
        local.setProperty("foo", "bar");

        PropertyEvalScriptBuilder builder = builderWithContext(local);

        // The generated script inherits a getProperty(String) method from PropertyWrapperForScripts.
        Condition condition = builder.build("getProperty(\"foo\").equals(\"bar\")");
        assertTrue("Script should evaluate to true when the property matches", condition.evaluate());

        // Change the property value and verify the script now evaluates to false.
        local.setProperty("foo", "baz");
        Condition conditionAfterChange = builder.build("getProperty(\"foo\").equals(\"bar\")");
        assertFalse("After changing the property the script should evaluate to false",
                conditionAfterChange.evaluate());
    }

    /** --------------------------------------------------------------------- **/
    /** 3. Invalid Java code must result in a CompileException.               **/
    /** --------------------------------------------------------------------- **/
    @Test(expected = CompileException.class)
    public void build_invalidScript_throwsCompileException()
            throws Exception {

        PropertyContainer dummyLocal = new SimplePropertyContainer();
        PropertyEvalScriptBuilder builder = builderWithContext(dummyLocal);

        // This is not valid Java; the compiler should reject it.
        builder.build("this is not valid java code");
    }

    /** --------------------------------------------------------------------- **/
    /** 4. Passing a null script should also lead to a CompileException.      **/
    /** --------------------------------------------------------------------- **/
    @Test(expected = CompileException.class)
    public void build_nullScript_throwsCompileException()
            throws Exception {

        PropertyContainer dummyLocal = new SimplePropertyContainer();
        PropertyEvalScriptBuilder builder = builderWithContext(dummyLocal);

        // Null is concatenated to the script prefix/suffix, producing the literal "null",
        // which is not a valid boolean expression for the generated method.
        builder.build(null);
    }

    /** --------------------------------------------------------------------- **/
    /** 5. Verify that the generated Condition implements the expected interface. **/
    /** --------------------------------------------------------------------- **/
    @Test
    public void build_generatedClass_implementsCondition()
            throws Exception {

        PropertyContainer dummyLocal = new SimplePropertyContainer();
        PropertyEvalScriptBuilder builder = builderWithContext(dummyLocal);

        Condition condition = builder.build("false");
        assertTrue("Generated object must implement Condition",
                condition instanceof Condition);
    }
}
