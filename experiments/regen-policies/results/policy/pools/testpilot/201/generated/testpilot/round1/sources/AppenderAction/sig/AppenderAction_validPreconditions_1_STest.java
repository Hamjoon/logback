package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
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
        // Mocks required for the test
        // -----------------------------------------------------------------
        // Mock the SAX Attributes – only the "class" attribute is queried.
        Attributes attrs = mock(Attributes.class);
        when(attrs.getValue("class")).thenReturn("ch.qos.logback.core.ConsoleAppender");

        // Mock the Logback Context – used to look‑up existing objects by name.
        Context context = mock(Context.class);

        // Mock the interpretation context to return the mocked Logback context.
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
        when(context.getObject(goodName)).thenReturn(null); // no existing appender
        boolean resultGood = action.callValidPreconditions(ic, goodName, attrs);
        assertThat("validPreconditions should succeed for a unique, non‑empty name", resultGood, is(true));

        // -----------------------------------------------------------------
        // 2. Invalid case – empty name.
        // -----------------------------------------------------------------
        String emptyName = "";
        // No need to stub context for this case; the method should fail before lookup.
        boolean resultEmpty = action.callValidPreconditions(ic, emptyName, attrs);
        assertThat("validPreconditions should reject an empty appender name", resultEmpty, is(false));

        // -----------------------------------------------------------------
        // 3. Invalid case – duplicate name already present in the context.
        // -----------------------------------------------------------------
        String duplicateName = "duplicateAppender";
        when(context.getObject(duplicateName)).thenReturn(new Object()); // simulate existing appender
        boolean resultDuplicate = action.callValidPreconditions(ic, duplicateName, attrs);
        assertThat("validPreconditions should reject a duplicate appender name", resultDuplicate, is(false));
    }
}
