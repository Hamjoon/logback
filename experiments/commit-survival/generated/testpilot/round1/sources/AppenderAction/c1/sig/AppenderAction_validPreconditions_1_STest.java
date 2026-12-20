package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class AppenderAction_validPreconditions_1_STest {

    @Test
    public void testValidPreconditions() throws Exception {
        // Create the object under test
        AppenderAction action = new AppenderAction();

        // Obtain the protected method via reflection
        Method validPreconditions = AppenderAction.class.getDeclaredMethod(
                "validPreconditions",
                SaxEventInterpretationContext.class,
                String.class,
                Attributes.class);
        validPreconditions.setAccessible(true);

        // Mock the required collaborators
        SaxEventInterpretationContext ic = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes attrs = Mockito.mock(Attributes.class);

        // -----------------------------------------------------------------
        // Scenario 1: a non‑null name – the method should return true
        // -----------------------------------------------------------------
        Mockito.when(ic.getModel()).thenReturn(null); // no existing model influences the outcome
        boolean ok = (Boolean) validPreconditions.invoke(action, ic, "myAppender", attrs);
        assertTrue("validPreconditions should succeed when name is provided", ok);

        // -----------------------------------------------------------------
        // Scenario 2: a null name – the method should return false
        // -----------------------------------------------------------------
        boolean notOk = (Boolean) validPreconditions.invoke(action, ic, null, attrs);
        assertFalse("validPreconditions should fail when name is null", notOk);
    }
}
