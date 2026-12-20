package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Attributes;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.*;

public class AppenderAction_validPreconditions_1_STest {

    /**
     * Tests the {@code validPreconditions} method of {@link AppenderAction}.
     * <p>
     * The method should return {@code true} when the appender name is non‑empty
     * and no appender with the same name is already present in the context.
     * It should return {@code false} when the name is empty or when a duplicate
     * appender already exists.
     * </p>
     */
    @Test
    public void testValidPreconditions() {
        // -----------------------------------------------------------------
        // Mocked SAX Attributes – only the "class" attribute is queried.
        // -----------------------------------------------------------------
        Attributes attrs = mock(Attributes.class);
        when(attrs.getValue("class")).thenReturn("ch.qos.logback.core.ConsoleAppender");

        // -----------------------------------------------------------------
        // Real Logback Context – easier than a mock for object‑lookup checks.
        // -----------------------------------------------------------------
        Context context = new ContextBase();

        // -----------------------------------------------------------------
        // Mocked interpretation context that returns the real Logback context.
        // -----------------------------------------------------------------
        SaxEventInterpretationContext ic = mock(SaxEventInterpretationContext.class);
        when(ic.getContext()).thenReturn(context);

        // -----------------------------------------------------------------
        // Helper subclass that exposes the protected method for testing.
        // -----------------------------------------------------------------
        class TestableAppenderAction extends AppenderAction {
            boolean callValidPreconditions(SaxEventInterpretationContext ic,
                                            String name,
                                            Attributes attributes) {
                return super.validPreconditions(ic, name, attributes);
            }
        }

        TestableAppenderAction action = new TestableAppenderAction();

        // -----------------------------------------------------------------
        // 1. Valid case – non‑empty name, no duplicate in the context.
        // -----------------------------------------------------------------
        String goodName = "myAppender";
        // No object with this name is put into the context → lookup returns null.
        boolean resultGood = action.callValidPreconditions(ic, goodName, attrs);
        assertThat("validPreconditions should succeed for a unique, non‑empty name",
                resultGood, is(true));

        // -----------------------------------------------------------------
        // 2. Invalid case – empty name.
        // -----------------------------------------------------------------
        String emptyName = "";
        boolean resultEmpty = action.callValidPreconditions(ic, emptyName, attrs);
        assertThat("validPreconditions should reject an empty appender name",
                resultEmpty, is(false));

        // -----------------------------------------------------------------
        // 3. Invalid case – duplicate name already present in the context.
        // -----------------------------------------------------------------
        String duplicateName = "duplicateAppender";
        // Simulate an existing appender with the same name.
        context.putObject(duplicateName, new Object());
        boolean resultDuplicate = action.callValidPreconditions(ic, duplicateName, attrs);
        assertThat("validPreconditions should reject a duplicate appender name",
                resultDuplicate, is(false));
    }
}
