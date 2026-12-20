package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.JoranConfiguratorBase;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.RuleStore;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.lang.reflect.Method;
import java.util.List;
import java.util.stream.Collectors;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.junit.Assert.assertTrue;

/**
 * Tests the protected {@code addElementSelectorAndActionAssociations} method of
 * {@link JoranConfiguratorBase}. The test uses a Mockito mock of {@link RuleStore}
 * to capture the selectors and transparent path parts that the configurator registers.
 */
public class JoranConfiguratorBase_addElementSelectorAndActionAssociations_1_SBTest {

    @Test
    public void testAddElementSelectorAndActionAssociations() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create a mock RuleStore that will record the calls made by the
        //    configurator.
        // -----------------------------------------------------------------
        RuleStore ruleStore = Mockito.mock(RuleStore.class);

        // -----------------------------------------------------------------
        // 2. Create a (mocked) instance of JoranConfiguratorBase that will
        //    execute the real protected method.
        // -----------------------------------------------------------------
        JoranConfiguratorBase configurator = Mockito.mock(
                JoranConfiguratorBase.class,
                Mockito.CALLS_REAL_METHODS);

        // -----------------------------------------------------------------
        // 3. Invoke the protected method via reflection.
        // -----------------------------------------------------------------
        Method addMethod = JoranConfiguratorBase.class
                .getDeclaredMethod("addElementSelectorAndActionAssociations", RuleStore.class);
        addMethod.setAccessible(true);
        addMethod.invoke(configurator, ruleStore);

        // -----------------------------------------------------------------
        // 4. Capture the selectors that were added to the RuleStore.
        // -----------------------------------------------------------------
        ArgumentCaptor<ElementSelector> selectorCaptor = ArgumentCaptor.forClass(ElementSelector.class);
        ArgumentCaptor<Action> actionCaptor = ArgumentCaptor.forClass(Action.class);
        Mockito.verify(ruleStore, Mockito.atLeastOnce())
                .addRule(selectorCaptor.capture(), actionCaptor.capture());

        List<String> selectorPatterns = selectorCaptor.getAllValues()
                .stream()
                .map(ElementSelector::toString)
                .collect(Collectors.toList());

        // -----------------------------------------------------------------
        // 5. Verify that a representative subset of selectors is present.
        // -----------------------------------------------------------------
        assertThat("Selector for variable must be registered",
                selectorPatterns, hasItem("*/variable"));
        assertThat("Selector for configuration/import must be registered",
                selectorPatterns, hasItem("configuration/import"));
        assertThat("Selector for configuration/timestamp must be registered",
                selectorPatterns, hasItem("configuration/timestamp"));
        assertThat("Selector for */appender must be registered",
                selectorPatterns, hasItem("*/appender"));
        assertThat("Selector for */if/then must be registered",
                selectorPatterns, hasItem("*/if/then"));
        assertThat("Selector for */if/else must be registered",
                selectorPatterns, hasItem("*/if/else"));
        assertThat("Selector for */appender/sift must be registered",
                selectorPatterns, hasItem("*/appender/sift"));

        // -----------------------------------------------------------------
        // 6. Capture the transparent path parts that were added.
        // -----------------------------------------------------------------
        ArgumentCaptor<String> transparentCaptor = ArgumentCaptor.forClass(String.class);
        Mockito.verify(ruleStore, Mockito.atLeastOnce())
                .addTransparentPathPart(transparentCaptor.capture());

        List<String> transparentParts = transparentCaptor.getAllValues();

        // -----------------------------------------------------------------
        // 7. Verify that the expected transparent path parts are present.
        // -----------------------------------------------------------------
        assertTrue("Transparent part 'if' must be registered", transparentParts.contains("if"));
        assertTrue("Transparent part 'then' must be registered", transparentParts.contains("then"));
        assertTrue("Transparent part 'else' must be registered", transparentParts.contains("else"));
        assertTrue("Transparent part 'sift' must be registered", transparentParts.contains("sift"));
    }
}
