package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Arrays;
import java.util.List;

/**
 * Tests for {@link SimpleRuleStore#removeTransparentPathParts(ElementPath)}.
 */
public class SimpleRuleStore_removeTransparentPathParts_5_STest {

    @Test
    public void testRemoveTransparentPathParts() {
        // Arrange: create a rule store and declare some transparent path parts
        SimpleRuleStore ruleStore = new SimpleRuleStore();
        ruleStore.addTransparentPathPart("transparent");
        ruleStore.addTransparentPathPart("skip");

        // Build an ElementPath that contains both transparent and non‑transparent parts
        ElementPath original = new ElementPath();
        original.addElement("root");
        original.addElement("transparent");
        original.addElement("child");
        original.addElement("skip");
        original.addElement("leaf");

        // Act: invoke the method under test
        ElementPath filtered = ruleStore.removeTransparentPathParts(original);

        // Assert: the returned path should have the transparent parts removed
        List<String> expected = Arrays.asList("root", "child", "leaf");
        assertThat(filtered.getElementPath(), is(expected));

        // Additionally, ensure the original path is left untouched
        List<String> originalExpected = Arrays.asList("root", "transparent", "child", "skip", "leaf");
        assertThat(original.getElementPath(), is(originalExpected));
    }
}
