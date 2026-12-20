package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.DynamicConverter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.List;

/**
 * Tests for {@link DynamicConverter#setOptionList(java.util.List)}.
 */
public class DynamicConverter_setOptionList_4_SBTest {

    /**
     * A concrete subclass that exposes the protected {@code optionList} field
     * via a public accessor so that we can verify the effect of {@code setOptionList}.
     */
    private static class TestConverter extends DynamicConverter<Object> {
        List<String> getOptionList() {
            return this.optionList;
        }
    }

    @Test
    public void testSetOptionList() {
        // Arrange
        TestConverter converter = new TestConverter();
        List<String> expected = Arrays.asList("first", "second", "third");

        // Act
        converter.setOptionList(expected);

        // Assert – the internal list should be the same instance that was supplied
        assertSame("The option list should be stored by reference", expected, converter.getOptionList());

        // Act – set a different list and verify the reference changes
        List<String> another = Arrays.asList("alpha", "beta");
        converter.setOptionList(another);
        assertSame("The option list should be replaced with the new reference", another, converter.getOptionList());

        // Act – set null and verify the field becomes null
        converter.setOptionList(null);
        assertNull("Setting a null option list should result in a null field", converter.getOptionList());
    }
}
