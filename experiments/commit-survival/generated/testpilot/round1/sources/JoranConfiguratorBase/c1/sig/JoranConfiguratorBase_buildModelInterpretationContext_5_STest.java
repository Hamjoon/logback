package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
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
 * {@link RuleStore} contains at least one element selector (i.e. the default
 * rules have been registered).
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

        // The context must have a non‑null RuleStore.
        RuleStore ruleStore = mic.getRuleStore();
        assertNotNull("RuleStore inside SaxEventInterpretationContext should not be null", ruleStore);

        // The default rule set registers several element selectors (e.g., "if",
        // "then", "else", "appender", etc.). Verify that at least one selector is present.
        // SaxEventInterpretationContext stores selectors in a List<ElementPath> returned by getElementPath().
        assertThat("RuleStore should contain at least one element selector",
                ruleStore.getElementPath().size(), Matchers.greaterThan(0));
    }
}
