package ch.qos.logback.core.joran.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.util.beans.BeanDescription;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.AggregationType;
import ch.qos.logback.core.util.PropertySetterException;
import ch.qos.logback.core.util.StringUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Test for {@link PropertySetter#setContext(Context)}.
 * Verifies that the context is propagated both to the {@link PropertySetter}
 * itself (via {@link ContextAwareBase}) and to its internal
 * {@code aggregationAssessor} field.
 */
public class PropertySetter_setContext_1_SBTest {

    // a minimal bean used as the target of PropertySetter
    public static class DummyBean {
        // no properties needed for this test
    }

    @Test
    public void testSetContext() throws Exception {
        // Arrange: create a mock Context and a PropertySetter for a dummy bean
        Context mockContext = Mockito.mock(Context.class);
        BeanDescriptionCache cache = new BeanDescriptionCache(); // required by the constructor
        PropertySetter setter = new PropertySetter(cache, new DummyBean());

        // Act: invoke the method under test
        setter.setContext(mockContext);

        // Assert 1: the PropertySetter itself should return the same context
        assertSame("PropertySetter should expose the context set via setContext",
                mockContext, setter.getContext());

        // Assert 2: the internal aggregationAssessor must have received the same context
        // The field is private; use reflection to obtain it.
        Field aggField = PropertySetter.class.getDeclaredField("aggregationAssessor");
        aggField.setAccessible(true);
        Object aggregationAssessor = aggField.get(setter);
        assertNotNull("aggregationAssessor should be non‑null after construction", aggregationAssessor);

        // aggregationAssessor extends ContextAwareBase, so we can call getContext()
        assertTrue("aggregationAssessor should be a ContextAwareBase",
                aggregationAssessor instanceof ContextAwareBase);
        Context assessorContext = ((ContextAwareBase) aggregationAssessor).getContext();

        assertSame("aggregationAssessor must receive the same context as the PropertySetter",
                mockContext, assessorContext);
    }
}
