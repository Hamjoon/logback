package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.Context;
import org.codehaus.commons.compiler.CompileException;
import org.junit.Test;

import java.lang.reflect.InvocationTargetException;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link PropertyEvalScriptBuilder}.
 *
 * <p>The suite covers:
 * <ul>
 *   <li>public API extraction</li>
 *   <li>basic functional tests</li>
 *   <li>edge‑case and exception handling tests</li>
 * </ul>
 *
 * <p>Only classes that are part of the supplied source or that we define
 * explicitly in this file are used – no external mocking frameworks are
 * employed.
 */
public class PropertyEvalScriptBuilderTest {

    /* --------------------------------------------------------------------- */
    /*  Helper concrete implementations for the required interfaces          */
    /* --------------------------------------------------------------------- */

    /** Minimal {@link PropertyContainer} implementation used by the tests. */
    private static class SimplePropertyContainer implements PropertyContainer {
        private final Map<String, String> map = new HashMap<>();

        @Override
        public void addSubstitutionProperty(String key, String value) {
            map.put(key, value);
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

    /**
     * In the real Logback library {@code Context} extends {@code PropertyContainer}.
     * For the purpose of these tests we provide a tiny stub that implements both
     * interfaces.
     */
    private static class SimpleContext implements Context, PropertyContainer {
        private final Map<String, String> map = new HashMap<>();

        // -----------------------------------------------------------------
        // PropertyContainer part
        // -----------------------------------------------------------------
        @Override
        public void addSubstitutionProperty(String key, String value) {
            map.put(key, value);
        }

        @Override
        public String getProperty(String key) {
            return map.get(key);
        }

        @Override
        public Map<String, String> getCopyOfPropertyMap() {
            return new HashMap<>(map);
        }

        // -----------------------------------------------------------------
        // Context part – only the methods required by the test harness are
        // provided as no‑op implementations.
        // -----------------------------------------------------------------
        @Override public String getName() { return "simple-context"; }
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
        @Override public void addStatus(ch.qos.logback.core.status.Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public ch.qos.logback.core.status.StatusManager getStatusManager() { return null; }
    }

    /**
     * The generated script class extends this stub.  It only needs to expose the
     * {@code setPropertyContainers} method used by {@link PropertyEvalScriptBuilder#build(String)}.
     */
    public static class PropertyWrapperForScripts {
        public void setPropertyContainers(PropertyContainer pc1, PropertyContainer pc2) {
            // No‑op – the tests only need the method to exist.
        }
    }

    /* --------------------------------------------------------------------- */
    /*  1.  Public API extraction (for documentation / sanity)               */
    /* --------------------------------------------------------------------- */

    // Constructor
    // public PropertyEvalScriptBuilder(PropertyContainer localPropContainer)

    // Method
    // public Condition build(String script) throws IllegalAccessException,
    //        CompileException, InstantiationException, SecurityException,
    //        NoSuchMethodException, IllegalArgumentException,
    //        InvocationTargetException

    /* --------------------------------------------------------------------- */
    /*  2.  Basic functional tests                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void constructorShouldAcceptNonNullContainer() {
        PropertyContainer pc = new SimplePropertyContainer();
        PropertyEvalScriptBuilder builder = new PropertyEvalScriptBuilder(pc);
        assertNotNull(builder);
    }

    @Test
    public void buildShouldCompileAndEvaluateTrueScript() throws Exception {
        PropertyContainer pc = new SimplePropertyContainer();
        PropertyEvalScriptBuilder builder = new PropertyEvalScriptBuilder(pc);
        builder.setContext(new SimpleContext());

        Condition condition = builder.build("true");
        assertNotNull(condition);
        assertTrue("The script \"true\" must evaluate to true", condition.evaluate());
    }

    @Test
    public void buildShouldCompileAndEvaluateFalseScript() throws Exception {
        PropertyContainer pc = new SimplePropertyContainer();
        PropertyEvalScriptBuilder builder = new PropertyEvalScriptBuilder(pc);
        builder.setContext(new SimpleContext());

        Condition condition = builder.build("false");
        assertNotNull(condition);
        assertFalse("The script \"false\" must evaluate to false", condition.evaluate());
    }

    /* --------------------------------------------------------------------- */
    /*  3.  Edge‑case & exception handling tests                              */
    /* --------------------------------------------------------------------- */

    @Test(expected = CompileException.class)
    public void buildShouldThrowCompileExceptionForEmptyScript() throws Exception {
        PropertyContainer pc = new SimplePropertyContainer();
        PropertyEvalScriptBuilder builder = new PropertyEvalScriptBuilder(pc);
        builder.setContext(new SimpleContext());

        // The script is empty -> resulting source is syntactically invalid.
        builder.build("");
    }

    @Test(expected = NullPointerException.class)
    public void buildShouldThrowNPEWhenScriptIsNull() throws Exception {
        PropertyContainer pc = new SimplePropertyContainer();
        PropertyEvalScriptBuilder builder = new PropertyEvalScriptBuilder(pc);
        builder.setContext(new SimpleContext());

        builder.build(null);
    }

    @Test
    public void evaluateShouldPropagateRuntimeExceptionFromScript() throws Exception {
        PropertyContainer pc = new SimplePropertyContainer();
        PropertyEvalScriptBuilder builder = new PropertyEvalScriptBuilder(pc);
        builder.setContext(new SimpleContext());

        // The script throws NumberFormatException when evaluated.
        Condition condition = builder.build("java.lang.Integer.parseInt(\"abc\") == 0");

        try {
            condition.evaluate();
            fail("Expected NumberFormatException to be thrown from evaluate()");
        } catch (NumberFormatException e) {
            // Expected path
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void buildShouldThrowIllegalArgumentExceptionWhenScriptContainsInvalidJava() throws Exception {
        PropertyContainer pc = new SimplePropertyContainer();
        PropertyEvalScriptBuilder builder = new PropertyEvalScriptBuilder(pc);
        builder.setContext(new SimpleContext());

        // This script compiles but the generated method signature is invalid
        // because of a missing return statement – Janino reports it as an
        // IllegalArgumentException.
        builder.build("return");
    }
}
