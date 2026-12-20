/**
 * JUnit 4 test class for {@link ActionUtil}.
 *
 * The tests cover:
 * <ul>
 *   <li>Conversion from String to {@link ActionUtil.Scope} (including case‑insensitivity
 *       and default handling).</li>
 *   <li>Setting a property with each possible {@link ActionUtil.Scope} value
 *       (LOCAL, CONTEXT and SYSTEM).</li>
 * </ul>
 *
 * The test uses real Logback classes only (no mocks).  For the CONTEXT scope a
 * {@link ch.qos.logback.core.ContextBase} instance is used – it is part of the
 * Logback core library and implements the required {@code Context} interface.
 */
package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.ContextBase;
import org.junit.After;
import org.junit.Test;

import static org.junit.Assert.*;

public class ActionUtilTest {

    /** System property key used in the SYSTEM‑scope test. */
    private static final String SYS_PROP_KEY = "ActionUtilTest.sysKey";

    /** Ensure that a system property set by a test does not leak to other tests. */
    @After
    public void tearDown() {
        System.clearProperty(SYS_PROP_KEY);
    }

    /* --------------------------------------------------------------------- */
    /*                     Tests for stringToScope()                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void stringToScopeShouldReturnSYSTEMWhenExactMatch() {
        assertEquals(Scope.SYSTEM, ActionUtil.stringToScope("SYSTEM"));
    }

    @Test
    public void stringToScopeShouldBeCaseInsensitive() {
        assertEquals(Scope.SYSTEM, ActionUtil.stringToScope("system"));
        assertEquals(Scope.CONTEXT, ActionUtil.stringToScope("cOnTeXt"));
        assertEquals(Scope.LOCAL, ActionUtil.stringToScope("LoCaL"));
    }

    @Test
    public void stringToScopeShouldReturnCONTEXTWhenMatchesContext() {
        assertEquals(Scope.CONTEXT, ActionUtil.stringToScope("CONTEXT"));
    }

    @Test
    public void stringToScopeShouldReturnLOCALForUnknownValues() {
        assertEquals(Scope.LOCAL, ActionUtil.stringToScope("unknown"));
        assertEquals(Scope.LOCAL, ActionUtil.stringToScope(""));
        assertEquals(Scope.LOCAL, ActionUtil.stringToScope("   "));
    }

    @Test(expected = NullPointerException.class)
    public void stringToScopeShouldThrowNPEWhenNull() {
        // The implementation calls equalsIgnoreCase on the enum name, which throws NPE for a null argument.
        ActionUtil.stringToScope(null);
    }

    /* --------------------------------------------------------------------- */
    /*                     Tests for setProperty()                           */
    /* --------------------------------------------------------------------- */

    /**
     * Helper method that creates a fresh {@link ModelInterpretationContext}
     * backed by a {@link ContextBase}.  The returned MIC has an empty property
     * map and a fresh context, making each test independent.
     */
    private ModelInterpretationContext freshMic() {
        ContextBase context = new ContextBase();
        return new ModelInterpretationContext(context);
    }

    @Test
    public void setPropertyWithLocalScopeAddsSubstitutionProperty() {
        ModelInterpretationContext mic = freshMic();
        String key = "localKey";
        String value = "localValue";

        // Act
        ActionUtil.setProperty(mic, key, value, Scope.LOCAL);

        // Assert: the property should be stored in the MIC's substitution map
        assertEquals(value, mic.getProperty(key));
        // The context should remain untouched
        assertNull(mic.getContext().getProperty(key));
    }

    @Test
    public void setPropertyWithContextScopeStoresInContext() {
        ModelInterpretationContext mic = freshMic();
        String key = "ctxKey";
        String value = "ctxValue";

        // Act
        ActionUtil.setProperty(mic, key, value, Scope.CONTEXT);

        // Assert: the property must be visible via the underlying Context
        assertEquals(value, mic.getContext().getProperty(key));
        // It must NOT be stored as a substitution property inside the MIC
        assertNull(mic.getProperty(key));
    }

    @Test
    public void setPropertyWithSystemScopeSetsSystemProperty() {
        ModelInterpretationContext mic = freshMic();
        String value = "systemValue";

        // Ensure the property is not present before the call
        assertNull(System.getProperty(SYS_PROP_KEY));

        // Act
        ActionUtil.setProperty(mic, SYS_PROP_KEY, value, Scope.SYSTEM);

        // Assert: the system property must have been set
        assertEquals(value, System.getProperty(SYS_PROP_KEY));

        // The MIC itself should remain untouched for this key
        assertNull(mic.getProperty(SYS_PROP_KEY));
        assertNull(mic.getContext().getProperty(SYS_PROP_KEY));
    }

    @Test
    public void setPropertyWithAllScopesDoesNotCrossContaminate() {
        ModelInterpretationContext mic = freshMic();

        // LOCAL
        ActionUtil.setProperty(mic, "k1", "v1", Scope.LOCAL);
        // CONTEXT
        ActionUtil.setProperty(mic, "k2", "v2", Scope.CONTEXT);
        // SYSTEM
        ActionUtil.setProperty(mic, SYS_PROP_KEY, "v3", Scope.SYSTEM);

        // Verify each container holds only its own entry
        assertEquals("v1", mic.getProperty("k1"));
        assertNull(mic.getContext().getProperty("k1"));
        assertNull(System.getProperty("k1"));

        assertEquals("v2", mic.getContext().getProperty("k2"));
        assertNull(mic.getProperty("k2"));
        assertNull(System.getProperty("k2"));

        assertEquals("v3", System.getProperty(SYS_PROP_KEY));
        assertNull(mic.getProperty(SYS_PROP_KEY));
        assertNull(mic.getContext().getProperty(SYS_PROP_KEY));
    }
}
