package ch.qos.logback.core.joran.event;

import org.junit.Test;

import static org.junit.Assert.*;

public class StartEvent_getAttributes_1_SBTest {

    @Test
    public void testGetAttributes() throws Exception {
        // -----------------------------------------------------------------
        // 1. Build the ElementPath instance via reflection (avoids a direct
        //    compile‑time dependency on the spi package).
        // -----------------------------------------------------------------
        Class<?> elementPathClass = Class.forName("ch.qos.logback.core.joran.spi.ElementPath");
        Object elementPath = elementPathClass.getDeclaredConstructor().newInstance();
        // elementPath.addElement("root");
        elementPathClass.getMethod("addElement", String.class).invoke(elementPath, "root");

        // -----------------------------------------------------------------
        // 2. Build the Attributes instance via reflection.
        // -----------------------------------------------------------------
        Class<?> attributesClass = Class.forName("ch.qos.logback.core.joran.spi.Attributes");
        Object attrs = attributesClass.getDeclaredConstructor().newInstance();
        // attrs.addAttribute("name", "value");
        attributesClass.getMethod("addAttribute", String.class, String.class)
                       .invoke(attrs, "name", "value");

        // -----------------------------------------------------------------
        // 3. Create the StartEvent using its (ElementPath, Attributes) ctor.
        // -----------------------------------------------------------------
        Class<?> startEventClass = StartEvent.class; // same package, safe to reference
        Object event = startEventClass.getConstructor(elementPathClass, attributesClass)
                                      .newInstance(elementPath, attrs);

        // -----------------------------------------------------------------
        // 4. Verify that getAttributes() returns the exact same instance that
        //    we supplied.
        // -----------------------------------------------------------------
        Object returnedAttrs = startEventClass.getMethod("getAttributes")
                                              .invoke(event);
        assertSame("StartEvent should return the same Attributes instance that was supplied",
                   attrs, returnedAttrs);

        // -----------------------------------------------------------------
        // 5. Verify that the attribute value is preserved.
        // -----------------------------------------------------------------
        String value = (String) attributesClass.getMethod("getValue", String.class)
                                               .invoke(returnedAttrs, "name");
        assertEquals("Attribute value should be preserved", "value", value);
    }
}
