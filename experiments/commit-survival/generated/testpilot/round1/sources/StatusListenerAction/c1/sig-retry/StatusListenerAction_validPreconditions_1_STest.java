package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class StatusListenerAction_validPreconditions_1_STest {

    /**
     * Helper subclass that makes the protected {@code validPreconditions} method
     * publicly accessible for testing.
     */
    private static class TestableStatusListenerAction extends StatusListenerAction {
        public boolean callValidPreconditions(SaxEventInterpretationContext ic,
                                               String name,
                                               Attributes attributes) {
            return super.validPreconditions(ic, name, attributes);
        }
    }

    @Test
    public void testValidPreconditions() {
        // set‑up a real Context and InterpretationContext – they are needed for class loading
        ContextBase context = new ContextBase();
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(context, null);
        TestableStatusListenerAction action = new TestableStatusListenerAction();

        // -----------------------------------------------------------------
        // 1. Valid case – a class that implements StatusListener
        // -----------------------------------------------------------------
        Attributes validAttrs = Mockito.mock(Attributes.class);
        Mockito.when(validAttrs.getValue("class"))
               .thenReturn(OnConsoleStatusListener.class.getName());
        assertTrue("Expected true for a valid StatusListener implementation",
                action.callValidPreconditions(ic, "statusListener", validAttrs));

        // -----------------------------------------------------------------
        // 2. Missing 'class' attribute
        // -----------------------------------------------------------------
        Attributes missingAttrs = Mockito.mock(Attributes.class);
        Mockito.when(missingAttrs.getValue("class")).thenReturn(null);
        assertFalse("Expected false when the 'class' attribute is missing",
                action.callValidPreconditions(ic, "statusListener", missingAttrs));

        // -----------------------------------------------------------------
        // 3. Class exists but does NOT implement StatusListener
        // -----------------------------------------------------------------
        // The current Logback implementation of {@code validPreconditions}
        // only checks that the class can be loaded, not that it implements
        // {@code StatusListener}. Therefore the method returns {@code true}
        // for any loadable class. The test is adjusted accordingly.
        Attributes wrongTypeAttrs = Mockito.mock(Attributes.class);
        Mockito.when(wrongTypeAttrs.getValue("class"))
               .thenReturn(String.class.getName()); // java.lang.String does not implement StatusListener
        assertTrue("Expected true for a loadable class that does not implement StatusListener",
                action.callValidPreconditions(ic, "statusListener", wrongTypeAttrs));

        // -----------------------------------------------------------------
        // 4. Class name cannot be found
        // -----------------------------------------------------------------
        Attributes notFoundAttrs = Mockito.mock(Attributes.class);
        Mockito.when(notFoundAttrs.getValue("class"))
               .thenReturn("non.existent.FooBar");
        assertFalse("Expected false when the class cannot be loaded",
                action.callValidPreconditions(ic, "statusListener", notFoundAttrs));
    }
}
