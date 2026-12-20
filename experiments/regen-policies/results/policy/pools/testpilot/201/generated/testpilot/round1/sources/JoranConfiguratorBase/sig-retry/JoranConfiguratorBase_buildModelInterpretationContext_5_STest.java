package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.JoranConfiguratorBase;
import ch.qos.logback.core.joran.conditional.ElseAction;
import ch.qos.logback.core.joran.conditional.IfAction;
import ch.qos.logback.core.joran.conditional.ThenAction;
import ch.qos.logback.core.joran.sanity.AppenderWithinAppenderSanityChecker;
import ch.qos.logback.core.joran.sanity.SanityChecker;
import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.action.PropertyAction;
import ch.qos.logback.core.joran.action.ImportAction;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Test for {@link JoranConfiguratorBase#buildModelInterpretationContext()}.
 */
public class JoranConfiguratorBase_buildModelInterpretationContext_5_STest {

    /**
     * Minimal concrete subclass exposing the protected members needed for the test.
     */
    private static class TestConfigurator extends JoranConfiguratorBase {

        TestConfigurator() {
            // JoranConfiguratorBase has a no‑arg constructor.
        }

        @Override
        protected void addInstanceRules(RuleStore rs) {
            // No instance‑specific rules needed for this test.
        }

        /** Calls the protected {@code buildModelInterpretationContext()} and returns the created context. */
        public SaxEventInterpretationContext buildContext() {
            super.buildModelInterpretationContext();          // builds and stores the context internally
            return this.interpretationContext;               // protected field in the base class
        }

        /** Expose the rule store created by {@code buildModelInterpretationContext()}. */
        public RuleStore getRuleStore() {
            return this.ruleStore;
        }

        /** Expose the sanity checker created by {@code buildModelInterpretationContext()}. */
        public SanityChecker getSanityChecker() {
            return this.sanityChecker;
        }

        /** Expose the model processor created by {@code buildModelInterpretationContext()}. */
        public Object getModelProcessor() {
            return this.modelProcessor;
        }
    }

    @Test
    public void testBuildModelInterpretationContext() {
        // Arrange
        TestConfigurator configurator = new TestConfigurator();
        configurator.setContext(new ContextBase());

        // Act
        SaxEventInterpretationContext ctx = configurator.buildContext();

        // Assert – basic non‑null checks
        assertNotNull("Interpretation context must not be null", ctx);

        RuleStore ruleStore = configurator.getRuleStore();
        assertNotNull("RuleStore must be present", ruleStore);

        SanityChecker sanityChecker = configurator.getSanityChecker();
        assertNotNull("SanityChecker must be present", sanityChecker);

        // Assert – sanity checker type
        assertThat(sanityChecker, Matchers.instanceOf(AppenderWithinAppenderSanityChecker.class));

        // Assert – a few default rules are registered
        // 1. configuration/property → PropertyAction
        ElementSelector propSel = new ElementSelector("configuration/property");
        assertNotNull("Rule for configuration/property must exist", ruleStore.getAction(propSel));
        assertThat(ruleStore.getAction(propSel), Matchers.instanceOf(PropertyAction.class));

        // 2. configuration/import → ImportAction
        ElementSelector importSel = new ElementSelector("configuration/import");
        assertNotNull("Rule for configuration/import must exist", ruleStore.getAction(importSel));
        assertThat(ruleStore.getAction(importSel), Matchers.instanceOf(ImportAction.class));

        // 3. configuration/if → IfAction
        ElementSelector ifSel = new ElementSelector("configuration/if");
        assertNotNull("Rule for configuration/if must exist", ruleStore.getAction(ifSel));
        assertThat(ruleStore.getAction(ifSel), Matchers.instanceOf(IfAction.class));

        // 4. configuration/else → ElseAction
        ElementSelector elseSel = new ElementSelector("configuration/else");
        assertNotNull("Rule for configuration/else must exist", ruleStore.getAction(elseSel));
        assertThat(ruleStore.getAction(elseSel), Matchers.instanceOf(ElseAction.class));

        // 5. configuration/then → ThenAction
        ElementSelector thenSel = new ElementSelector("configuration/then");
        assertNotNull("Rule for configuration/then must exist", ruleStore.getAction(thenSel));
        assertThat(ruleStore.getAction(thenSel), Matchers.instanceOf(ThenAction.class));

        // Verify that the default model processor is set
        assertThat(configurator.getModelProcessor(), Matchers.instanceOf(DefaultProcessor.class));
    }
}
