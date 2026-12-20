package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for {@link CompositeConverter}.
 *
 * The tests use simple concrete subclasses of the abstract
 * {@code CompositeConverter} and {@code Converter} classes defined
 * inside the test file.  This approach respects the requirement not
 * to mock or otherwise alter the library code while still providing
 * real objects for exercising the logic.
 */
public class CompositeConverterTest {

    /**
     * A very small concrete {@code Converter} that appends a constant
     * string to the buffer.  The {@code convert} method simply returns
     * the constant; the {@code write} method appends that constant.
     */
    private static class ConstantConverter extends Converter<String> {
        private final String constant;
        private Converter<String> next;

        ConstantConverter(String constant) {
            this.constant = constant;
        }

        @Override
        public String convert(String event) {
            // ignore the incoming event – we just return the constant
            return constant;
        }

        @Override
        public void write(StringBuilder buf, String event) {
            buf.append(convert(event));
        }

        @Override
        public void setNext(Converter<String> next) {
            this.next = next;
        }

        @Override
        public Converter<String> getNext() {
            return next;
        }

        @Override
        public String toString() {
            return "ConstantConverter[" + constant + "]";
        }
    }

    /**
     * A concrete {@code CompositeConverter} that simply forwards the
     * intermediate string unchanged (identity transformation) or,
     * when a flag is set, converts it to upper‑case.  This allows us
     * to verify that {@code transform} is called with the correct
     * data.
     */
    private static class IdentityCompositeConverter extends CompositeConverter<String> {
        private final boolean upperCase;

        IdentityCompositeConverter() {
            this(false);
        }

        IdentityCompositeConverter(boolean upperCase) {
            this.upperCase = upperCase;
        }

        @Override
        protected String transform(String event, String in) {
            // event parameter is not used in this simple implementation
            return upperCase ? in.toUpperCase() : in;
        }

        @Override
        public String toString() {
            // delegate to super for readability
            return super.toString();
        }
    }

    @Test
    public void testConvert_WithSingleChild_ShouldReturnChildOutput() {
        // Arrange
        ConstantConverter child = new ConstantConverter("hello");
        IdentityCompositeConverter cc = new IdentityCompositeConverter();
        cc.setChildConverter(child);

        // Act
        String result = cc.convert("ignored-event");

        // Assert
        assertEquals("hello", result);
    }

    @Test
    public void testConvert_WithMultipleChildren_ShouldConcatenateOutputs() {
        // Arrange
        ConstantConverter first = new ConstantConverter("first-");
        ConstantConverter second = new ConstantConverter("second-");
        ConstantConverter third = new ConstantConverter("third");

        // Build the chain: first -> second -> third
        first.setNext(second);
        second.setNext(third);

        IdentityCompositeConverter cc = new IdentityCompositeConverter();
        cc.setChildConverter(first);

        // Act
        String result = cc.convert("event");

        // Assert
        assertEquals("first-second-third", result);
    }

    @Test
    public void testConvert_WithTransformUpperCase_ShouldApplyTransformation() {
        // Arrange
        ConstantConverter child = new ConstantConverter("mixED");
        IdentityCompositeConverter cc = new IdentityCompositeConverter(true); // upper‑case flag
        cc.setChildConverter(child);

        // Act
        String result = cc.convert("any");

        // Assert
        assertEquals("MIXED", result);
    }

    @Test
    public void testConvert_WithNoChild_ShouldReturnEmptyStringAfterTransform() {
        // Arrange
        IdentityCompositeConverter cc = new IdentityCompositeConverter();

        // Act
        String result = cc.convert("event");

        // Assert
        // No child ⇒ intermediary string is empty, transform returns empty as well
        assertEquals("", result);
    }

    @Test
    public void testGetAndSetChildConverter() {
        // Arrange
        ConstantConverter child = new ConstantConverter("x");
        IdentityCompositeConverter cc = new IdentityCompositeConverter();

        // Act & Assert
        assertNull("Initially childConverter should be null", cc.getChildConverter());

        cc.setChildConverter(child);
        assertSame("Getter should return the same instance set via setter", child, cc.getChildConverter());
    }

    @Test
    public void testToString_IncludesFormattingInfoAndChildren() {
        // Arrange
        ConstantConverter child = new ConstantConverter("c");
        IdentityCompositeConverter cc = new IdentityCompositeConverter();

        // Without formattingInfo and without child
        String withoutBoth = cc.toString();
        assertTrue("toString should contain class name", withoutBoth.contains("CompositeConverter"));
        assertFalse("toString should not contain 'children' when there is no child", withoutBoth.contains("children"));

        // Add a child
        cc.setChildConverter(child);
        String withChild = cc.toString();
        assertTrue("toString should contain the child description", withChild.contains(child.toString()));
        assertTrue("toString should contain the word 'children'", withChild.contains("children"));

        // Add a formattingInfo (non‑null)
        FormatInfo fmt = new FormatInfo(); // default instance; details are irrelevant for the test
        cc.setFormattingInfo(fmt);
        String withFormatting = cc.toString();
        assertTrue("toString should contain formattingInfo when it is set", withFormatting.contains(fmt.toString()));
    }

    @Test
    public void testConvert_ChildWritesNullStringBuilderContent() {
        // This test ensures that even if a child converter writes nothing,
        // the transform method still receives an empty string.
        ConstantConverter emptyChild = new ConstantConverter("");
        IdentityCompositeConverter cc = new IdentityCompositeConverter();
        cc.setChildConverter(emptyChild);

        String result = cc.convert("event");
        assertEquals("", result);
    }
}
