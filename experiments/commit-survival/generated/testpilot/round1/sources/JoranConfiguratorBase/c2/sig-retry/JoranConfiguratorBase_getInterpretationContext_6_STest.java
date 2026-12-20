package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;

public class JoranConfiguratorBase_getInterpretationContext_6_STest {

    @Test
    public void testGetInterpretationContext() {
        // Use the concrete JoranConfigurator (a subclass of JoranConfiguratorBase)
        JoranConfiguratorBase configurator = new JoranConfigurator();

        // Obtain the interpretation context twice
        SaxEventInterpretationContext ctx1 = configurator.getInterpretationContext();
        SaxEventInterpretationContext ctx2 = configurator.getInterpretationContext();

        // The context must never be null
        assertNotNull("InterpretationContext should not be null", ctx1);
        // Subsequent calls should return the same cached instance
        assertSame(
            "Subsequent calls should return the same SaxEventInterpretationContext instance",
            ctx1,
            ctx2
        );
    }
}
