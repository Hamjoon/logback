package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class PropertySetter_setContext_1_SBTest {

    @Test
    public void testSetContext() throws Exception {
        // Arrange: create a dummy target object and the PropertySetter under test
        Object dummyTarget = new Object();
        BeanDescriptionCache cache = new BeanDescriptionCache();   // new constructor requirement
        PropertySetter setter = new PropertySetter(cache, dummyTarget);

        // Verify initial state: no context on the setter nor on its aggregationAssessor
        assertNull("setter should start with no context", setter.getContext());

        // aggregationAssessor is a private field; obtain it via reflection
        Field aggField = PropertySetter.class.getDeclaredField("aggregationAssessor");
        aggField.setAccessible(true);
        Object aggregationAssessor = aggField.get(setter);
        assertTrue("aggregationAssessor should be a ContextAwareBase",
                aggregationAssessor instanceof ContextAwareBase);
        ContextAwareBase aggBase = (ContextAwareBase) aggregationAssessor;
        assertNull("aggregationAssessor should start with no context", aggBase.getContext());

        // Act: set a mock Context
        Context mockContext = Mockito.mock(Context.class);
        setter.setContext(mockContext);

        // Assert: the setter's own context is set
        assertSame("setter's context must be the mock context", mockContext, setter.getContext());

        // Assert: the aggregationAssessor's context is also set
        assertSame("aggregationAssessor's context must be the mock context",
                mockContext, aggBase.getContext());
    }
}
