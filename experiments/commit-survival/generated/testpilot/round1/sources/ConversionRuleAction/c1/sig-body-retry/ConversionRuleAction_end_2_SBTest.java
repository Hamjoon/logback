package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.mockito.Mockito.*;

public class ConversionRuleAction_end_2_SBTest {

    @Test
    public void testEnd() throws Exception {
        // ------------------------------------------------------------
        // Arrange – create the action and inject the fields that
        // begin() would normally set.
        // ------------------------------------------------------------
        ConversionRuleAction action = new ConversionRuleAction();

        Field conversionWordField = ConversionRuleAction.class
                .getDeclaredField("conversionWord");
        conversionWordField.setAccessible(true);
        conversionWordField.set(action, "myWord");

        Field converterClassField = ConversionRuleAction.class
                .getDeclaredField("converterClass");
        converterClassField.setAccessible(true);
        // java.lang.Object has a public no‑arg constructor – perfect for the test.
        converterClassField.set(action, "java.lang.Object");

        // ------------------------------------------------------------
        // Mock the SaxEventInterpretationContext.  The end() method
        // ultimately calls addInstanceConverter on the underlying
        // InterpretationContext, which SaxEventInterpretationContext
        // inherits, so we can verify the call directly on the mock.
        // ------------------------------------------------------------
        SaxEventInterpretationContext saxEc = mock(SaxEventInterpretationContext.class);

        // ------------------------------------------------------------
        // Act – invoke the method under test.
        // ------------------------------------------------------------
        action.end(saxEc, "anyElementName");

        // ------------------------------------------------------------
        // Assert – verify that the expected registration took place.
        // ------------------------------------------------------------
        verify(saxEc, times(1)).addInstanceConverter("myWord", Object.class);
    }
}
