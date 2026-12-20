package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link PropertyWrapperForScripts#setPropertyContainers(PropertyContainer, PropertyContainer)}.
 */
public class PropertyWrapperForScripts_setPropertyContainers_1_STest {

    @Test
    public void testSetPropertyContainers() {
        // Arrange: create a PropertyWrapperForScripts instance and two mock PropertyContainers
        PropertyContainer wrapper = new PropertyWrapperForScripts();

        PropertyContainer local = Mockito.mock(PropertyContainer.class);
        PropertyContainer context = Mockito.mock(PropertyContainer.class);

        // Stub the mock containers
        // local container knows "foo" and "common"
        Mockito.when(local.getProperty("foo")).thenReturn("localFoo");
        Mockito.when(local.getProperty("common")).thenReturn("localCommon");
        // context container knows "bar" and also "common"
        Mockito.when(context.getProperty("bar")).thenReturn("contextBar");
        Mockito.when(context.getProperty("common")).thenReturn("contextCommon");
        // any other key returns null (default behaviour of mock)

        // Act: set the containers on the wrapper
        ((PropertyWrapperForScripts) wrapper).setPropertyContainers(local, context);

        // Assert: values are resolved according to the precedence rules
        // 1. Local container takes precedence over context
        assertThat(wrapper.getProperty("foo"), is("localFoo"));
        // 2. Keys only present in context are returned from context
        assertThat(wrapper.getProperty("bar"), is("contextBar"));
        // 3. When a key exists in both, local wins
        assertThat(wrapper.getProperty("common"), is("localCommon"));
        // 4. Unknown keys yield null
        assertNull(wrapper.getProperty("unknown"));
    }
}
