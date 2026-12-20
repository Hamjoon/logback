package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;

import static org.junit.Assert.*;

public class MagentaCompositeConverterTest {

    /**
     * Simple concrete {@link Converter} that returns a predefined string
     * and records whether {@link #convert(Object)} was invoked.
     */
    private static class StubConverter extends Converter<Object> {
        private final String toReturn;
        private boolean called = false;

        StubConverter(String toReturn) {
            this.toReturn = toReturn;
        }

        @Override
        public String convert(Object event) {
            called = true;
            return toReturn;
        }

        boolean wasCalled() {
            return called;
        }
    }

    /**
     * Verify that {@link MagentaCompositeConverter#getForegroundColorCode(Object)}
     * returns a non‑null, non‑empty string.  The actual value is defined in
     * {@code ANSIConstants.MAGENTA_FG} – we only assert that the method works
     * and produces a usable token.
     */
    @Test
    public void testGetForegroundColorCode_NotNullOrEmpty() {
        MagentaCompositeConverter<Object> converter = new MagentaCompositeConverter<>();
        String code = converter.getForegroundColorCode(new Object());
        assertNotNull("Color code must not be null", code);
        assertFalse("Color code must not be empty", code.isEmpty());
    }

    /**
     * The {@code transform} method should embed the original text inside the
     * colour escape sequence returned by {@code getForegroundColorCode}.  We
     * check that the result contains the original payload and that the colour
     * code appears before the payload.
     */
    @Test
    public void testTransformWrapsInputWithColorCode() {
        MagentaCompositeConverter<Object> converter = new MagentaCompositeConverter<>();
        Object event = new Object();

        String payload = "sample-text";
        String colorCode = converter.getForegroundColorCode(event);
        String result = converter.transform(event, payload);

        // The result must contain the original payload.
        assertTrue("Result should contain the original payload", result.contains(payload));

        // The colour code should appear before the payload.
        int index = result.indexOf(colorCode);
        assertTrue("Colour code must appear before the payload", index >= 0 && index < result.indexOf(payload));
    }

    /**
     * When a child {@link Converter} is attached, {@code convert} must delegate
     * to the child, then apply the colour transformation.  The test verifies
     * both delegation and the presence of the colour code in the final output.
     */
    @Test
    public void testConvertDelegatesToChildAndAppliesColor() {
        MagentaCompositeConverter<Object> converter = new MagentaCompositeConverter<>();
        StubConverter child = new StubConverter("child-output");
        converter.setChildConverter(child);

        Object event = new Object();
        String result = converter.convert(event);

        // Child must have been invoked.
        assertTrue("Child converter should have been called", child.wasCalled());

        // Result must contain the child's output.
        assertTrue("Result must contain the child's output", result.contains("child-output"));

        // Result must contain the colour code before the child's output.
        String colorCode = converter.getForegroundColorCode(event);
        int codePos = result.indexOf(colorCode);
        int childPos = result.indexOf("child-output");
        assertTrue("Colour code must appear before child's output", codePos >= 0 && codePos < childPos);
    }

    /**
     * The getter and setter for the child converter must be consistent.
     */
    @Test
    public void testSetAndGetChildConverter() {
        MagentaCompositeConverter<Object> converter = new MagentaCompositeConverter<>();
        StubConverter child = new StubConverter("any");
        converter.setChildConverter(child);

        Converter<Object> retrieved = converter.getChildConverter();
        assertSame("Getter should return the same instance set by the setter", child, retrieved);
    }

    /**
     * Ensure that calling {@code convert} with a child that returns {@code null}
     * does not throw an exception and still produces a colour‑wrapped string
     * (the inner text may be {@code null}, which should be treated as the string
     * {@code "null"} by the underlying implementation).  This guards against
     * NPEs in the transformation logic.
     */
    @Test
    public void testConvertWhenChildReturnsNull() {
        MagentaCompositeConverter<Object> converter = new MagentaCompositeConverter<>();
        StubConverter child = new StubConverter(null);
        converter.setChildConverter(child);

        Object event = new Object();
        String result = converter.convert(event);

        // The conversion should succeed and produce a non‑null result.
        assertNotNull("Result should not be null even if child returns null", result);

        // The colour code must still be present.
        String colorCode = converter.getForegroundColorCode(event);
        assertTrue("Result must contain the colour code", result.contains(colorCode));
    }
}
