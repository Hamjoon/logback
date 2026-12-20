package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class SaxEventInterpretationContext_getCopyOfPropertyMap_8_SBTest {

    @Test
    public void testGetCopyOfPropertyMap() {
        // Arrange: create a real Context and put a property into it
        ContextBase context = new ContextBase();
        context.putProperty("ctxKey", "ctxValue");

        // Create the SaxEventInterpretationContext with the above context.
        // The constructor requires a Context and a SaxEventInterpreter; we can pass null for the interpreter
        // because the test does not depend on interpreter behaviour.
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(context, null);

        // Add an additional property directly to the interpretation context
        ic.addSubstitutorProperty("icKey", "icValue");

        // Act: obtain a copy of the property map
        Map<String, String> copy1 = ic.getCopyOfPropertyMap();

        // Assert: the copy is not null and contains both properties
        assertNotNull("The copy of the property map should not be null", copy1);
        assertEquals("ctxValue", copy1.get("ctxKey"));
        assertEquals("icValue", copy1.get("icKey"));
        assertEquals(2, copy1.size());

        // Modify the returned map and ensure it does not affect the internal state
        copy1.put("newKey", "newValue");

        // Obtain a fresh copy and verify the new entry is absent
        Map<String, String> copy2 = ic.getCopyOfPropertyMap();
        assertNull("The internal map should not contain the entry added to the previous copy",
                copy2.get("newKey"));
        assertEquals(2, copy2.size());

        // Also verify that the original entries are still present
        assertEquals("ctxValue", copy2.get("ctxKey"));
        assertEquals("icValue", copy2.get("icKey"));
    }
}
