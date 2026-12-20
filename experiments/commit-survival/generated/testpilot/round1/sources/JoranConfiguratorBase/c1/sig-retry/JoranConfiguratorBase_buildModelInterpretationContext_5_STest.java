package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@code buildModelInterpretationContext()} method of
 * {@link JoranConfiguratorBase}. The test verifies that the method creates a
 * non‑null {@link SaxEventInterpretationContext} and that the associated
 * {@link RuleStore} contains at least one default element selector (e.g. the
 * "appender" selector).
 */
public class JoranConfiguratorBase_buildModelInterpretationContext_5_STest {

    /**
     * Minimal concrete subclass of {@link JoranConfiguratorBase} required to
     * invoke the protected {@code buildModelInterpretationContext()} method.
     */
    private static class TestConfigurator extends JoranConfiguratorBase {
        TestConfigurator() {
            // JoranConfiguratorBase extends ContextAwareBase, so we need a context.
            setContext(new ContextBase());
        }

        @Override
        public void addInstanceRules(RuleStore rs) {
            // No additional instance rules for this test.
        }

        @Override
        public void addImplicitRules(RuleStore rs) {
            // No additional implicit rules for this test.
        }
    }

    @Test
    public void testBuildModelInterpretationContext() throws Exception {
        // Arrange
        TestConfigurator configurator = new TestConfigurator();

        // Act
        configurator.buildModelInterpretationContext();

        // Retrieve the protected field 'modelInterpretationContext' via reflection.
        Field micField = JoranConfiguratorBase.class.getDeclaredField("modelInterpretationContext");
        micField.setAccessible(true);
        Object micObject = micField.get(configurator);

        // Assert that the interpretation context was created.
        assertNotNull("modelInterpretationContext should not be null", micObject);
        assertTrue("modelInterpretationContext should be a SaxEventInterpretationContext",
                micObject instanceof SaxEventInterpretationContext);

        SaxEventInterpretationContext mic = (SaxEventInterpretationContext) micObject;

        // SaxEventInterpretationContext implements RuleStore, so we can treat it as such.
        RuleStore ruleStore = (RuleStore) mic;
        assertNotNull("RuleStore inside SaxEventInterpretationContext should not be null", ruleStore);

        // Verify that at least one default selector (e.g., "appender") is registered.
        ElementPath selector = new ElementPath("appender");
        assertNotNull("Default rule for selector \"appender\" should be present",
                ruleStore.matchElementPath(selector));

        // As an additional safety net, ensure that the rule store contains *some* selector.
        // We do this via reflection on the concrete SimpleRuleStore implementation.
        Field rsField = ruleStore.getClass().getDeclaredField("elementPathList");
        rsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        java.util.List<ElementPath> selectors = (java.util.List<ElementPath>) rsField.get(ruleStore);
        assertThat("RuleStore should contain at least one element selector",
                selectors.size(), Matchers.greaterThan(0));
    }
}
