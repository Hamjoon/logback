package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class JoranConfiguratorBase_getInterpretationContext_6_SBTest {

    /**
     * Verifies that {@link JoranConfiguratorBase#getInterpretationContext()} simply
     * delegates to the underlying {@link SaxEventInterpreter} and returns the
     * exact {@link SaxEventInterpretationContext} instance that the interpreter
     * provides.
     */
    @Test
    public void testGetInterpretationContext() throws Exception {
        // Arrange – create mocks for the interpreter and its context
        SaxEventInterpretationContext expectedContext = mock(SaxEventInterpretationContext.class);
        SaxEventInterpreter mockInterpreter = mock(SaxEventInterpreter.class);
        when(mockInterpreter.getSaxEventInterpretationContext()).thenReturn(expectedContext);

        // Create a concrete (anonymous) subclass of the abstract JoranConfiguratorBase
        JoranConfiguratorBase configurator = new JoranConfiguratorBase() {
            @Override
            protected void addInstanceRules(RuleStore ruleStore) {
                // No rules needed for this test
            }

            @Override
            protected void addImplicitRules(RuleStore ruleStore) {
                // No rules needed for this test
            }

            @Override
            protected void addInstanceConverterRules(RuleStore ruleStore) {
                // No rules needed for this test
            }

            @Override
            protected void addInstanceModelActionRules(RuleStore ruleStore) {
                // No rules needed for this test
            }

            @Override
            protected void addInstanceSanityCheckerRules(RuleStore ruleStore) {
                // No rules needed for this test
            }

            @Override
            protected void addInstanceConditionalActionRules(RuleStore ruleStore) {
                // No rules needed for this test
            }

            @Override
            protected void addInstanceModelProcessorRules(RuleStore ruleStore) {
                // No rules needed for this test
            }

            @Override
            protected void addInstanceModelActionRules(RuleStore ruleStore) {
                // No rules needed for this test
            }

            @Override
            protected void addInstanceModelProcessorRules(RuleStore ruleStore) {
                // No rules needed for this test
            }

            @Override
            protected void addInstanceModelActionRules(RuleStore ruleStore) {
                // No rules needed for this test
            }

            @Override
            protected void addInstanceModelProcessorRules(RuleStore ruleStore) {
                // No rules needed for this test
            }

            @Override
            protected void addInstanceModelActionRules(RuleStore ruleStore) {
                // No rules needed for this test
            }

            @Override
            protected void addInstanceModelProcessorRules(RuleStore ruleStore) {
                // No rules needed for this test
            }

            @Override
            protected void addInstanceModelActionRules(RuleStore ruleStore) {
                // No rules needed for this test
            }

            @Override
            protected void addInstanceModelProcessorRules(RuleStore ruleStore) {
                // No rules needed for this test
            }

            @Override
            protected void addInstanceModelActionRules(RuleStore ruleStore) {
                // No rules needed for this test
            }

            @Override
            protected void addInstanceModelProcessorRules(RuleStore ruleStore) {
                // No rules needed for this test
            }

            @Override
            protected void addInstanceModelActionRules(RuleStore ruleStore) {
                // No rules needed for this test
            }

            @Override
            protected void addInstanceModelProcessorRules(RuleStore ruleStore) {
                // No rules needed for this test
            }

            @Override
            protected void addInstanceModelActionRules(RuleStore ruleStore) {
                // No rules needed for this test
            }

            @Override
            protected void addInstanceModelProcessorRules(RuleStore ruleStore) {
                // No rules needed for this test
            }

            @Override
            protected void addInstanceModelActionRules(RuleStore ruleStore) {
                // No rules needed for this test
            }

            @Override
            protected void addInstanceModelProcessorRules(RuleStore ruleStore) {
                // No rules needed for this test
            }

            @Override
            protected void addInstanceModelActionRules(RuleStore ruleStore) {
                // No rules needed for this test
            }

            @Override
            protected void addInstanceModelProcessorRules(RuleStore ruleStore) {
                // No rules needed for this test
            }

            @Override
            protected void addInstanceModelActionRules(RuleStore ruleStore) {
                // No rules needed for this test
            }

            @Override
            protected void addInstanceModelProcessorRules(RuleStore ruleStore) {
                // No rules needed for this test
            }

            @Override
            protected void addInstanceModelActionRules(RuleStore ruleStore) {
                // No rules needed for this test
            }

            @Override
            protected void addInstanceModelProcessorRules(RuleStore ruleStore) {
                // No rules needed for this test
            }

            @Override
            protected void addInstanceModelActionRules(RuleStore ruleStore) {
                // No rules needed for this test
            }

            @Override
            protected void addInstanceModelProcessorRules(RuleStore ruleStore) {
                // No rules needed for this test
            }

            @Override
            protected void addInstanceModelActionRules(RuleStore ruleStore) {
                // No rules needed for this test
            }

            @Override
            protected void addInstanceModelProcessorRules(RuleStore ruleStore) {
                // No rules needed for this test
            }

            // The above repetitive overrides are required only because the abstract
            // class defines many protected abstract methods.  They are intentionally
            // left empty because the test focuses solely on getInterpretationContext().
        };

        // Inject the mock interpreter into the configurator via reflection
        Field interpreterField = JoranConfiguratorBase.class.getDeclaredField("saxEventInterpreter");
        interpreterField.setAccessible(true);
        interpreterField.set(configurator, mockInterpreter);

        // Act – retrieve the interpretation context
        SaxEventInterpretationContext actualContext = configurator.getInterpretationContext();

        // Assert – the returned context is exactly the mock we prepared
        assertSame("The returned SaxEventInterpretationContext should be the one provided by the interpreter",
                expectedContext, actualContext);

        // Verify that the configurator indeed called the interpreter's getter exactly once
        verify(mockInterpreter, times(1)).getSaxEventInterpretationContext();
    }
}
