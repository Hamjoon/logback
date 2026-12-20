package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.After;
import org.junit.Test;

import static org.junit.Assert.*;

public class ActionUtilTest {

    /* --------------------------------------------------------------------
     *  Helper methods
     * -------------------------------------------------------------------- */

    /**
     * Creates a fresh {@link ModelInterpretationContext} backed by a simple
     * {@link ContextBase}.  The returned MIC is ready to receive substitution
     * properties and context properties.
     */
    private ModelInterpretationContext createMic() {
        Context context = new ContextBase();
        return new ModelInterpretationContext(context);
    }

    /**
     * Removes a system property if it has been set during a test.
     */
    @After
    public void clearSystemProperties() {
        System.clearProperty("test.key");
    }

    /* --------------------------------------------------------------------
     *  Tests for ActionUtil.stringToScope(...)
     * -------------------------------------------------------------------- */

    @Test
    public void stringToScope_returnsSYSTEM_whenExactMatch() {
        assertEquals(ActionUtil.Scope.SYSTEM,
                ActionUtil.stringToScope("SYSTEM"));
    }

    @Test
    public void stringToScope_isCaseInsensitive() {
        assertEquals(ActionUtil.Scope.CONTEXT,
                ActionUtil.stringToScope("cOnTeXt"));
        assertEquals(ActionUtil.Scope.SYSTEM,
                ActionUtil.stringToScope("sYsTeM"));
    }

    @Test
    public void stringToScope_returnsLOCAL_forUnknownValue() {
        assertEquals(ActionUtil.Scope.LOCAL,
                ActionUtil.stringToScope("something-else"));
    }

    @Test
    public void stringToScope_returnsLOCAL_forNull() {
        // equalsIgnoreCase safely handles null, therefore the default LOCAL is returned.
        assertEquals(ActionUtil.Scope.LOCAL,
                ActionUtil.stringToScope(null));
    }

    /* --------------------------------------------------------------------
     *  Tests for ActionUtil.setProperty(...)
     * -------------------------------------------------------------------- */

    @Test
    public void setProperty_withLocalScope_addsSubstitutionProperty() {
        ModelInterpretationContext mic = createMic();

        ActionUtil.setProperty(mic, "localKey", "localValue", ActionUtil.Scope.LOCAL);

        // The property should be visible through MIC's getProperty method
        assertEquals("localValue", mic.getProperty("localKey"));
    }

    @Test
    public void setProperty_withContextScope_putsPropertyInContext() {
        ModelInterpretationContext mic = createMic();
        Context context = mic.getContext();

        ActionUtil.setProperty(mic, "ctxKey", "ctxValue", ActionUtil.Scope.CONTEXT);

        // ContextBase implements Context and provides a getProperty method.
        assertEquals("ctxValue", context.getProperty("ctxKey"));
    }

    @Test
    public void setProperty_withSystemScope_setsSystemProperty() {
        ModelInterpretationContext mic = createMic();

        ActionUtil.setProperty(mic, "test.key", "systemValue", ActionUtil.Scope.SYSTEM);

        assertEquals("systemValue", System.getProperty("test.key"));
    }

    @Test(expected = NullPointerException.class)
    public void setProperty_localScope_nullKey_throwsNPE() {
        ModelInterpretationContext mic = createMic();
        ActionUtil.setProperty(mic, null, "someValue", ActionUtil.Scope.LOCAL);
    }

    @Test(expected = NullPointerException.class)
    public void setProperty_contextScope_nullKey_throwsNPE() {
        ModelInterpretationContext mic = createMic();
        ActionUtil.setProperty(mic, null, "someValue", ActionUtil.Scope.CONTEXT);
    }

    @Test(expected = NullPointerException.class)
    public void setProperty_systemScope_nullKey_throwsNPE() {
        ModelInterpretationContext mic = createMic();
        // OptionHelper.setSystemProperty ultimately calls System.setProperty,
        // which throws NPE when the key is null.
        ActionUtil.setProperty(mic, null, "someValue", ActionUtil.Scope.SYSTEM);
    }

    @Test
    public void setProperty_withEmptyKey_isHandledGracefully() {
        ModelInterpretationContext mic = createMic();

        // Empty string is a legal key for the underlying maps; we just verify that
        // the value is stored where we expect it.
        ActionUtil.setProperty(mic, "", "emptyKeyValue", ActionUtil.Scope.LOCAL);
        assertEquals("emptyKeyValue", mic.getProperty(""));

        ActionUtil.setProperty(mic, "", "emptyKeyValueCtx", ActionUtil.Scope.CONTEXT);
        assertEquals("emptyKeyValueCtx", mic.getContext().getProperty(""));

        ActionUtil.setProperty(mic, "", "emptyKeyValueSys", ActionUtil.Scope.SYSTEM);
        assertEquals("emptyKeyValueSys", System.getProperty(""));
    }
}
