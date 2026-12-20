package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ImportAction_validPreconditions_1_SBTest {

    /**
     * The {@code ImportAction} validates that a {@code resource} (or {@code url}) attribute is present.
     * It does **not** validate a {@code class} attribute – the attribute is simply ignored.
     * Therefore the test must always provide a valid {@code resource} value and then verify that
     * the presence, absence or invalidity of a {@code class} attribute does not affect the
     * outcome of {@code validPreconditions}.
     */
    @Test
    public void testValidPreconditions() throws Exception {
        // Prepare the action and obtain a handle to the protected method
        ImportAction action = new ImportAction();
        Method validPreconditionsMethod = ImportAction.class.getDeclaredMethod(
                "validPreconditions",
                SaxEventInterpretationContext.class,
                String.class,
                Attributes.class);
        validPreconditionsMethod.setAccessible(true);

        // Mock the interpretation context – its behaviour is irrelevant for the validator
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);

        // -----------------------------------------------------------------
        // 1. No "class" attribute – should be considered valid
        // -----------------------------------------------------------------
        Attributes attrsNoClass = Mockito.mock(Attributes.class);
        // required attribute for ImportAction
        Mockito.when(attrsNoClass.getValue("resource")).thenReturn("dummyResource.xml");
        // class attribute is absent
        Mockito.when(attrsNoClass.getValue("class")).thenReturn(null);
        boolean resultNoClass = (Boolean) validPreconditionsMethod.invoke(action, ctx, "import", attrsNoClass);
        assertTrue("validPreconditions should return true when no class attribute is present", resultNoClass);

        // -----------------------------------------------------------------
        // 2. Valid class name – should still be considered valid
        // -----------------------------------------------------------------
        Attributes attrsValidClass = Mockito.mock(Attributes.class);
        Mockito.when(attrsValidClass.getValue("resource")).thenReturn("dummyResource.xml");
        Mockito.when(attrsValidClass.getValue("class")).thenReturn("java.lang.String");
        boolean resultValidClass = (Boolean) validPreconditionsMethod.invoke(action, ctx, "import", attrsValidClass);
        assertTrue("validPreconditions should return true for a valid class attribute", resultValidClass);

        // -----------------------------------------------------------------
        // 3. Invalid (non‑existent) class name – should still be considered valid
        // -----------------------------------------------------------------
        Attributes attrsInvalidClass = Mockito.mock(Attributes.class);
        Mockito.when(attrsInvalidClass.getValue("resource")).thenReturn("dummyResource.xml");
        Mockito.when(attrsInvalidClass.getValue("class")).thenReturn("non.existent.FooBarBaz");
        boolean resultInvalidClass = (Boolean) validPreconditionsMethod.invoke(action, ctx, "import", attrsInvalidClass);
        assertTrue("validPreconditions should return true for an invalid class attribute (class is ignored)", resultInvalidClass);
    }
}
