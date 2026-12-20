package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.RuleStore;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class JoranConfiguratorBase_buildModelInterpretationContext_5_SBTest {

    @Test
    public void testBuildModelInterpretationContext() throws Exception {
        // Arrange – use the concrete JoranConfigurator (a ready‑made subclass of JoranConfiguratorBase)
        JoranConfigurator configurator = new JoranConfigurator();
        Context mockContext = Mockito.mock(Context.class);
        configurator.setContext(mockContext);

        // Act – invoke the method under test
        configurator.buildModelInterpretationContext();

        // Assert – the protected field 'modelInterpretationContext' must be non‑null
        Field micField = JoranConfiguratorBase.class.getDeclaredField("modelInterpretationContext");
        micField.setAccessible(true);
        Object modelInterpretationContext = micField.get(configurator);
        assertNotNull("modelInterpretationContext should have been created", modelInterpretationContext);

        // The call to createAppenderBags() should have initialised the internal map that holds the appender bags.
        // In SaxEventInterpretationContext this map is called 'appenderBagMap'.
        Field bagMapField = modelInterpretationContext.getClass()
                .getDeclaredField("appenderBagMap");
        bagMapField.setAccessible(true);
        Object bagMap = bagMapField.get(modelInterpretationContext);
        assertNotNull("Appender bag map must be created by createAppenderBags()", bagMap);
        assertTrue("Appender bag map should be a java.util.Map", bagMap instanceof Map);
        assertTrue("Appender bag map should be empty after creation", ((Map<?, ?>) bagMap).isEmpty());
    }
}
