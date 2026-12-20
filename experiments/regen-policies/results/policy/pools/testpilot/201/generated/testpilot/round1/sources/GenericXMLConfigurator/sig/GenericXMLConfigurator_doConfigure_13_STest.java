package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import ch.qos.logback.core.spi.Status;
import ch.qos.logback.core.status.StatusUtil;
import org.junit.Test;
import org.xml.sax.InputSource;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.lessThanOrEqualTo;

/**
 * Tests {@link GenericXMLConfigurator#doConfigure(org.xml.sax.InputSource)}.
 */
public class GenericXMLConfigurator_doConfigure_13_STest {

    @Test
    public void testDoConfigure() throws Exception {
        // ------------------------------------------------------------
        // Arrange – create a minimal Logback context and a configurator
        // ------------------------------------------------------------
        ContextBase context = new ContextBase();

        GenericXMLConfigurator configurator = new GenericXMLConfigurator();
        configurator.setContext(context);
        // use the simplest rule store – it contains no rules, which is fine for an empty config
        configurator.setRuleStore(new SimpleRuleStore());
        configurator.setInterpretationContext(
                new SaxEventInterpretationContext(context, new DefaultNestedComponentRegistry()));

        // ------------------------------------------------------------
        // Arrange – a tiny, well‑formed XML configuration
        // ------------------------------------------------------------
        String xml = "<configuration></configuration>";
        InputSource inputSource = new InputSource(new java.io.StringReader(xml));

        // ------------------------------------------------------------
        // Act – invoke the method under test
        // ------------------------------------------------------------
        configurator.doConfigure(inputSource);

        // ------------------------------------------------------------
        // Assert – no error status should have been recorded
        // ------------------------------------------------------------
        // The highest status level recorded in the context's status manager must be
        // INFO or lower (i.e., no WARN/ERROR/FATAL).
        int highestLevel = StatusUtil.getHighestLevel(context.getStatusManager());
        assertThat("Configuration should not produce error statuses", highestLevel,
                lessThanOrEqualTo(Status.INFO));
    }
}
