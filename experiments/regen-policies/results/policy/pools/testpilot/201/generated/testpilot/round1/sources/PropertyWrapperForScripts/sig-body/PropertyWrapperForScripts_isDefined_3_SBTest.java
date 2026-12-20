package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link PropertyWrapperForScripts#isDefined(String)}.
 */
public class PropertyWrapperForScripts_isDefined_3_SBTest {

    @Test
    public void testIsDefined() {
        // Arrange – create mock PropertyContainers for local and context
        PropertyContainer local = Mockito.mock(PropertyContainer.class);
        PropertyContainer context = Mockito.mock(PropertyContainer.class);

        // Define behaviour: "localKey" is present only in the local container,
        // "contextKey" is present only in the context container,
        // "missingKey" is absent from both.
        Mockito.when(local.getProperty("localKey")).thenReturn("localValue");
        Mockito.when(local.getProperty(Mockito.anyString())).thenAnswer(invocation -> {
            String key = invocation.getArgument(0);
            return "localKey".equals(key) ? "localValue" : null;
        });
        Mockito.when(context.getProperty("contextKey")).thenReturn("contextValue");
        Mockito.when(context.getProperty(Mockito.anyString())).thenAnswer(invocation -> {
            String key = invocation.getArgument(0);
            return "contextKey".equals(key) ? "contextValue" : null;
        });

        // The class under test expects the two containers in its constructor.
        // The actual constructor signature in Logback is (PropertyContainer local, PropertyContainer context).
        PropertyWrapperForScripts wrapper = new PropertyWrapperForScripts(local, context);

        // Act & Assert – key defined in local container
        assertThat("Key defined in local should be reported as defined",
                wrapper.isDefined("localKey"), Matchers.is(true));

        // Act & Assert – key defined only in context container
        assertThat("Key defined in context should be reported as defined",
                wrapper.isDefined("contextKey"), Matchers.is(true));

        // Act & Assert – key not defined anywhere
        assertThat("Key not defined in either container should be reported as undefined",
                wrapper.isDefined("missingKey"), Matchers.is(false));
    }
}
