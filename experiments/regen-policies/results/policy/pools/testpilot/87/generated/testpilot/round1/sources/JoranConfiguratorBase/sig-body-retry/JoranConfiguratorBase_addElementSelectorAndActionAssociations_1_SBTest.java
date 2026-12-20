package ch.qos.logback.core.joran;

import ch.qos.logback.classic.joran.JoranConfigurator; // concrete subclass
import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.RuleStore;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.lang.reflect.Method;
import java.util.List;
import java.util.function.Supplier;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class JoranConfiguratorBase_addElementSelectorAndActionAssociations_1_SBTest {

    @Test
    public void testAddElementSelectorAndActionAssociations() throws Exception {
        // Arrange – a mock RuleStore that will record the interactions
        RuleStore mockRuleStore = Mockito.mock(RuleStore.class);

        // JoranConfigurator is a concrete subclass of JoranConfiguratorBase
        JoranConfigurator configurator = new JoranConfigurator();

        // Use reflection to make the protected method accessible
        Method method = JoranConfiguratorBase.class
                .getDeclaredMethod("addElementSelectorAndActionAssociations", RuleStore.class);
        method.setAccessible(true);

        // Act – invoke the method under test
        method.invoke(configurator, mockRuleStore);

        // Assert – verify that the expected selectors were added
        ArgumentCaptor<ElementSelector> selectorCaptor = ArgumentCaptor.forClass(ElementSelector.class);
        // the second argument is a functional interface (Supplier<Action>); we don't need its concrete type
        Mockito.verify(mockRuleStore, Mockito.times(21))
                .addRule(selectorCaptor.capture(), Mockito.<Supplier<?>>any());

        List<ElementSelector> capturedSelectors = selectorCaptor.getAllValues();
        // extract the pattern strings for easier assertion
        List<String> patterns = capturedSelectors.stream()
                .map(ElementSelector::getPathPattern)
                .toList();

        // Expected selector patterns (order is not important)
        String[] expectedPatterns = {
                "*/variable",
                "*/property",
                "*/substitutionProperty",
                "configuration/import",
                "configuration/timestamp",
                "configuration/shutdownHook",
                "configuration/sequenceNumberGenerator",
                "configuration/serializeModel",
                "configuration/define",
                "configuration/evaluator",
                "configuration/contextProperty",
                "configuration/conversionRule",
                "configuration/statusListener",
                "*/appender",
                "configuration/appender/appender-ref",
                "configuration/newRule",
                "*/param",
                "*/if",
                "*/if/then",
                "*/if/else",
                "*/appender/sift"
        };

        // each expected pattern must be present exactly once
        for (String expected : expectedPatterns) {
            assertThat("Selector pattern missing: " + expected,
                    patterns, hasItem(expected));
        }
        assertThat("Unexpected number of selector patterns", patterns, hasSize(21));

        // Verify transparent path parts
        Mockito.verify(mockRuleStore, Mockito.times(1)).addTransparentPathPart("if");
        Mockito.verify(mockRuleStore, Mockito.times(1)).addTransparentPathPart("then");
        Mockito.verify(mockRuleStore, Mockito.times(1)).addTransparentPathPart("else");
        Mockito.verify(mockRuleStore, Mockito.times(1)).addTransparentPathPart("sift");
        // No other transparent path parts should have been added
        Mockito.verifyNoMoreInteractions(mockRuleStore);
    }
}
