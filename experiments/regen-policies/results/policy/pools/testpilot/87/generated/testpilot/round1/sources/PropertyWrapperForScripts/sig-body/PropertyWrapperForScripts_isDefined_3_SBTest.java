package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.conditional.PropertyWrapperForScripts;
import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

public class PropertyWrapperForScripts_isDefined_3_SBTest {

    @Test
    public void testIsDefined() {
        // Arrange – create mocks for the local and context PropertyContainers
        PropertyContainer local = Mockito.mock(PropertyContainer.class);
        PropertyContainer context = Mockito.mock(PropertyContainer.class);

        // Stub the behavior of the mocks
        // key defined only in the local container
        Mockito.when(local.getProperty("localKey")).thenReturn("localValue");
        Mockito.when(local.getProperty(Mockito.anyString())).thenAnswer(invocation -> {
            String key = invocation.getArgument(0);
            return "localKey".equals(key) ? "localValue" : null;
        });

        // key defined only in the context container
        Mockito.when(context.getProperty("contextKey")).thenReturn("contextValue");
        Mockito.when(context.getProperty(Mockito.anyString())).thenAnswer(invocation -> {
            String key = invocation.getArgument(0);
            return "contextKey".equals(key) ? "contextValue" : null;
        });

        // Create the wrapper under test
        PropertyWrapperForScripts wrapper = new PropertyWrapperForScripts(local, context);

        // Act & Assert
        // 1. Key defined in the local container → should be reported as defined
        assertThat("localKey should be defined", wrapper.isDefined("localKey"), is(true));

        // 2. Key defined in the context container → should be reported as defined
        assertThat("contextKey should be defined", wrapper.isDefined("contextKey"), is(true));

        // 3. Key not defined anywhere → should be reported as not defined
        assertThat("undefinedKey should NOT be defined", wrapper.isDefined("undefinedKey"), is(false));
    }
}
