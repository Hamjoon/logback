package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.junit.Before;
import org.junit.After;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.xml.sax.Attributes;

import java.lang.reflect.Field;
import java.util.Collections;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link NewRuleAction}.
 *
 * The tests cover:
 * 1. Extraction of public method signatures.
 * 2. Normal behaviour of {@code begin}, {@code end} and {@code finish}.
 * 3. Edge‑case handling for missing/invalid attributes.
 * 4. Exception handling when the underlying rule store throws.
 *
 * The test class is written for JUnit‑4 and uses Mockito (deep stubs) only for
 * the collaborators required by {@code begin}.  All other interactions are
 * exercised on real objects.
 */
@RunWith(MockitoJUnitRunner.class)
public class NewRuleActionTest {

    private NewRuleAction action;

    @Mock
    private SaxEventInterpretationContext mockContext;

    @Mock
    private Attributes mockAttributes;

    @Before
    public void setUp() {
        action = new NewRuleAction();
    }

    /**
     * Utility method to read the private {@code inError} flag via reflection.
     */
    private boolean getInErrorFlag(NewRuleAction a) throws Exception {
        Field f = NewRuleAction.class.getDeclaredField("inError");
        f.setAccessible(true);
        return f.getBoolean(a);
    }

    /**
     * -----------------------------------------------------------------------
     * 1.  Public method signatures of NewRuleAction
     * -----------------------------------------------------------------------
     */
    @Test
    public void listPublicMethods() {
        // This test simply documents the signatures; it does not assert anything.
        // The signatures are:
        //   public void begin(SaxEventInterpretationContext ec, String localName, Attributes attributes)
        //   public void end(SaxEventInterpretContext ec, String n)
        //   public void finish(SaxEventInterpretationContext ec)
        //
        // The existence of the methods is verified by reflection.
        try {
            assertNotNull(NewRuleAction.class.getMethod("begin",
                    SaxEventInterpretationContext.class, String.class, Attributes.class));
            assertNotNull(NewRuleAction.class.getMethod("end",
                    SaxEventInterpretationContext.class, String.class));
            assertNotNull(NewRuleAction.class.getMethod("finish",
                    SaxEventInterpretationContext.class));
        } catch (NoSuchMethodException e) {
            fail("Expected public method not found: " + e.getMessage());
        }
    }

    /**
     * -----------------------------------------------------------------------
     * 2.  Basic successful execution of begin()
     * -----------------------------------------------------------------------
     */
    @Test
    public void beginWithValidAttributesShouldNotSetError() throws Exception {
        // arrange – valid attributes
        when(mockAttributes.getValue(Action.PATTERN_ATTRIBUTE)).thenReturn("somePattern");
        when(mockAttributes.getValue(Action.ACTION_CLASS_ATTRIBUTE)).thenReturn("java.lang.String");

        // Provide a dummy interpreter that safely accepts the rule.
        // We use deep stubs so that the chained calls succeed without throwing.
        SaxEventInterpretationContext ctx = mock(SaxEventInterpretationContext.class, RETURNS_DEEP_STUBS);
        when(ctx.getSaxEventInterpreter().getRuleStore().addRule(any(ElementSelector.class), anyString()))
                .thenAnswer(invocation -> null); // no‑op

        // act
        action.begin(ctx, "newRule", mockAttributes);

        // assert – no error flag set
        assertFalse("inError must be false for valid attributes", getInErrorFlag(action));
    }

    /**
     * -----------------------------------------------------------------------
     * 3.  Edge cases – missing or empty 'pattern' attribute
     * -----------------------------------------------------------------------
     */
    @Test
    public void beginWithNullPatternShouldSetError() throws Exception {
        when(mockAttributes.getValue(Action.PATTERN_ATTRIBUTE)).thenReturn(null);
        when(mockAttributes.getValue(Action.ACTION_CLASS_ATTRIBUTE)).thenReturn("java.lang.String");

        action.begin(mockContext, "newRule", mockAttributes);
        assertTrue("inError must be true when pattern is null", getInErrorFlag(action));
    }

    @Test
    public void beginWithEmptyPatternShouldSetError() throws Exception {
        when(mockAttributes.getValue(Action.PATTERN_ATTRIBUTE)).thenReturn("");
        when(mockAttributes.getValue(Action.ACTION_CLASS_ATTRIBUTE)).thenReturn("java.lang.String");

        action.begin(mockContext, "newRule", mockAttributes);
        assertTrue("inError must be true when pattern is empty", getInErrorFlag(action));
    }

    @Test
    public void beginWithBlankPatternShouldSetError() throws Exception {
        when(mockAttributes.getValue(Action.PATTERN_ATTRIBUTE)).thenReturn("   ");
        when(mockAttributes.getValue(Action.ACTION_CLASS_ATTRIBUTE)).thenReturn("java.lang.String");

        action.begin(mockContext, "newRule", mockAttributes);
        assertTrue("inError must be true when pattern is blank", getInErrorFlag(action));
    }

    /**
     * -----------------------------------------------------------------------
     * 4.  Edge cases – missing or empty 'actionClass' attribute
     * -----------------------------------------------------------------------
     */
    @Test
    public void beginWithNullActionClassShouldSetError() throws Exception {
        when(mockAttributes.getValue(Action.PATTERN_ATTRIBUTE)).thenReturn("somePattern");
        when(mockAttributes.getValue(Action.ACTION_CLASS_ATTRIBUTE)).thenReturn(null);

        action.begin(mockContext, "newRule", mockAttributes);
        assertTrue("inError must be true when actionClass is null", getInErrorFlag(action));
    }

    @Test
    public void beginWithEmptyActionClassShouldSetError() throws Exception {
        when(mockAttributes.getValue(Action.PATTERN_ATTRIBUTE)).thenReturn("somePattern");
        when(mockAttributes.getValue(Action.ACTION_CLASS_ATTRIBUTE)).thenReturn("");

        action.begin(mockContext, "newRule", mockAttributes);
        assertTrue("inError must be true when actionClass is empty", getInErrorFlag(action));
    }

    @Test
    public void beginWithBlankActionClassShouldSetError() throws Exception {
        when(mockAttributes.getValue(Action.PATTERN_ATTRIBUTE)).thenReturn("somePattern");
        when(mockAttributes.getValue(Action.ACTION_CLASS_ATTRIBUTE)).thenReturn("   ");

        action.begin(mockContext, "newRule", mockAttributes);
        assertTrue("inError must be true when actionClass is blank", getInErrorFlag(action));
    }

    /**
     * -----------------------------------------------------------------------
     * 5.  Exception handling – rule store throws an exception
     * -----------------------------------------------------------------------
     */
    @Test
    public void beginWhenRuleStoreThrowsShouldSetError() throws Exception {
        // arrange – valid attributes
        when(mockAttributes.getValue(Action.PATTERN_ATTRIBUTE)).thenReturn("validPattern");
        when(mockAttributes.getValue(Action.ACTION_CLASS_ATTRIBUTE)).thenReturn("java.lang.String");

        // mock the deep call chain so that addRule throws a RuntimeException
        SaxEventInterpretationContext ctx = mock(SaxEventInterpretationContext.class, RETURNS_DEEP_STUBS);
        doThrow(new RuntimeException("simulated rule store failure"))
                .when(ctx.getSaxEventInterpreter().getRuleStore())
                .addRule(any(ElementSelector.class), anyString());

        // act
        action.begin(ctx, "newRule", mockAttributes);

        // assert – error flag should be true
        assertTrue("inError must be true when addRule throws", getInErrorFlag(action));
    }

    /**
     * -----------------------------------------------------------------------
     * 6.  Empty end() and finish() methods – they should simply return without
     *     throwing any exception.
     * -----------------------------------------------------------------------
     */
    @Test
    public void endShouldDoNothingAndNotThrow() {
        // No special setup required – just call the method.
        try {
            action.end(mockContext, "newRule");
        } catch (Exception e) {
            fail("end() must not throw any exception, but threw: " + e);
        }
    }

    @Test
    public void finishShouldDoNothingAndNotThrow() {
        try {
            action.finish(mockContext);
        } catch (Exception e) {
            fail("finish() must not throw any exception, but threw: " + e);
        }
    }
}
