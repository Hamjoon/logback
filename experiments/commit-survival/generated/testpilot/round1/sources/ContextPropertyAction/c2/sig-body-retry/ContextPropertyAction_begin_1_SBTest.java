package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import java.lang.reflect.Field;

import static org.mockito.Mockito.verify;

/**
 * Tests the {@code begin} method of {@link ContextPropertyAction}.
 * The method is expected to log an error indicating that the
 * {@code contextProperty} element has been removed.
 */
public class ContextPropertyAction_begin_1_SBTest {

    @Test
    public void testBegin() throws Exception {
        // Arrange: mock the interpretation context that will receive the error
        SaxEventInterpretationContext mockEc = Mockito.mock(SaxEventInterpretationContext.class);

        // Create the action under test
        ContextPropertyAction action = new ContextPropertyAction();

        // The ActionBase (super‑class of ContextPropertyAction) stores the
        // interpretation context in a protected field named "interpretationContext".
        // We inject the mock via reflection.
        Field icField = ContextPropertyAction.class.getSuperclass()
                .getDeclaredField("interpretationContext");
        icField.setAccessible(true);
        icField.set(action, mockEc);

        // Act: invoke the method under test. The attributes argument is not used,
        // so we can safely pass {@code null}.
        action.begin(mockEc, "anyElementName", (Attributes) null);

        // Assert: verify that the expected error message was added to the context.
        String expectedMessage = "The [contextProperty] element has been removed. Please use [property] element instead";
        verify(mockEc).addError(expectedMessage);
    }
}
