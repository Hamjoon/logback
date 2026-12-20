package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import static org.junit.Assert.*;

public class PropertySetter_getObj_9_SBTest {

    @Test
    public void testGetObj() {
        // Arrange: create a simple target object
        java.util.List<String> target = new java.util.ArrayList<>();

        // PropertySetter can be constructed with just the target object or with a Context.
        // Using the constructor that accepts a Context to avoid any ambiguity.
        Context context = new ContextBase();
        PropertySetter setter = new PropertySetter(target, context);

        // Act: retrieve the object via getObj()
        Object result = setter.getObj();

        // Assert: the returned object must be the exact same instance that was supplied.
        assertSame("PropertySetter#getObj() should return the original object", target, result);
    }
}
