package ch.qos.logback.core.joran.util;

import org.junit.Test;

import static org.junit.Assert.*;

public class PropertySetter_getObj_9_SBTest {

    @Test
    public void testGetObj() {
        // Arrange: create a simple target object
        java.util.List<String> target = new java.util.ArrayList<>();

        // PropertySetter can be constructed with just the target object.
        PropertySetter setter = new PropertySetter(target);

        // Act: retrieve the object via getObj()
        Object result = setter.getObj();

        // Assert: the returned object must be the exact same instance that was supplied.
        assertSame("PropertySetter#getObj() should return the original object", target, result);
    }
}
