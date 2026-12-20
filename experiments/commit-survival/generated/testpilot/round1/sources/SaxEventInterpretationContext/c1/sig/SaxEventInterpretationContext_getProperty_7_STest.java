package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SaxEventInterpretationContext_getProperty_7_STest {

    @Test
    public void testGetProperty() {
        // Create a real Context and set a property on it
        Context context = new ContextBase();
        context.putProperty("sharedKey", "valueFromContext");

        // Create the SaxEventInterpretationContext with the above Context
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(context);

        // 1. Property should be retrieved from the underlying Context when not defined locally
        assertEquals("valueFromContext", ic.getProperty("sharedKey"));

        // 2. Define a local property that overrides the Context property
        ic.addSubstitutionProperty("sharedKey", "valueFromInterpretationContext");
        assertEquals("valueFromInterpretationContext", ic.getProperty("sharedKey"));

        // 3. A key that does not exist anywhere should return null
        assertNull(ic.getProperty("nonexistentKey"));
    }
}
