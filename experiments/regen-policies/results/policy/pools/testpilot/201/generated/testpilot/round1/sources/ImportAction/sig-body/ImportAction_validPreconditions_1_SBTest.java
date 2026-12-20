package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ImportAction_validPreconditions_1_SBTest {

    @Test
    public void testValidPreconditions() throws Exception {
        // Prepare the action and the reflection handle for the protected method
        ImportAction action = new ImportAction();
        Method validPreconditionsMethod = ImportAction.class.getDeclaredMethod(
                "validPreconditions",
                SaxEventInterpretationContext.class,
                String.class,
                Attributes.class);
        validPreconditionsMethod.setAccessible(true);

        // Mock the interpretation context (its behaviour is not used by the validator)
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);

        // 1. No "class" attribute – should be considered valid (ImportAction does not require it)
        Attributes attrsNoClass = Mockito.mock(Attributes.class);
        Mockito.when(attrsNoClass.getValue("class")).thenReturn(null);
        boolean resultNoClass = (Boolean) validPreconditionsMethod.invoke(action, ctx, "import", attrsNoClass);
        assertTrue("validPreconditions should return true when no class attribute is present", resultNoClass);

        // 2. Valid class name – should be considered valid
        Attributes attrsValidClass = Mockito.mock(Attributes.class);
        Mockito.when(attrsValidClass.getValue("class")).thenReturn("java.lang.String");
        boolean resultValidClass = (Boolean) validPreconditionsMethod.invoke(action, ctx, "import", attrsValidClass);
        assertTrue("validPreconditions should return true for a valid class attribute", resultValidClass);

        // 3. Invalid (non‑existent) class name – should be considered invalid
        Attributes attrsInvalidClass = Mockito.mock(Attributes.class);
        Mockito.when(attrsInvalidClass.getValue("class")).thenReturn("non.existent.FooBarBaz");
        boolean resultInvalidClass = (Boolean) validPreconditionsMethod.invoke(action, ctx, "import", attrsInvalidClass);
        assertFalse("validPreconditions should return false for an invalid class attribute", resultInvalidClass);
    }
}
