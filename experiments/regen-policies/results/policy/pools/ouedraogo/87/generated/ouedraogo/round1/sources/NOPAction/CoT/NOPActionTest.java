package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link NOPAction}.
 *
 * The class under test contains two public methods:
 * <ul>
 *   <li>void begin(SaxEventInterpretationContext ec, String name, Attributes attributes)</li>
 *   <li>void end(SaxEventInterpretationContext ec, String name)</li>
 * </ul>
 *
 * Both methods are intentionally empty – they must not throw exceptions,
 * must not modify the supplied context, and must tolerate {@code null}
 * arguments.
 */
public class NOPActionTest {

    /**
     * Helper that creates a minimal {@link SaxEventInterpretationContext}
     * instance. The constructor of {@code SaxEventInterpretationContext}
     * accepts a {@code Context} and a {@code SaxEventInterpreter}; for the
     * purpose of these tests we can safely pass {@code null} because the
     * {@code NOPAction} never accesses the context.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        // The real implementation allows null arguments; this keeps the test
        // independent of the rest of the Logback infrastructure.
        return new SaxEventInterpretationContext(null, null);
    }

    /**
     * Verifies that {@code begin} executes without throwing when all
     * arguments are {@code null}.
     */
    @Test
    public void testBeginWithNullParameters() {
        NOPAction action = new NOPAction();
        // No exception should be thrown
        action.begin(null, null, null);
        // The action should still be a valid object
        assertNotNull(action);
    }

    /**
     * Verifies that {@code begin} executes without throwing when supplied
     * with a non‑null, but otherwise unused, context, name and attributes.
     */
    @Test
    public void testBeginWithValidParameters() {
        NOPAction action = new NOPAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        String elementName = "sampleElement";
        Attributes attrs = new AttributesImpl(); // empty attribute list

        // The method must complete normally
        action.begin(ctx, elementName, attrs);
        // No state change is expected – the context of the action remains null
        assertNull(action.getContext());
    }

    /**
     * Verifies that {@code end} executes without throwing when all
     * arguments are {@code null}.
     */
    @Test
    public void testEndWithNullParameters() {
        NOPAction action = new NOPAction();
        // No exception should be thrown
        action.end(null, null);
        assertNotNull(action);
    }

    /**
     * Verifies that {@code end} executes without throwing when supplied
     * with a non‑null context and a normal element name.
     */
    @Test
    public void testEndWithValidParameters() {
        NOPAction action = new NOPAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        String elementName = "anotherElement";

        // The method must complete normally
        action.end(ctx, elementName);
        // Ensure the action's own context has not been altered
        assertNull(action.getContext());
    }

    /**
     * Edge‑case test: very long element name and a populated {@link Attributes}
     * instance. The method should still be a no‑op and must not throw.
     */
    @Test
    public void testBeginWithLongNameAndAttributes() {
        NOPAction action = new NOPAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // a long string (several hundred characters)
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 500; i++) {
            sb.append('a' + (i % 26));
        }
        String longName = sb.toString();

        // create attributes with a few entries
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "id", "id", "CDATA", "123");
        attrs.addAttribute("", "type", "type", "CDATA", "example");

        // Should not throw any exception
        action.begin(ctx, longName, attrs);
        // No side‑effects expected
        assertNull(action.getContext());
    }

    /**
     * Edge‑case test: empty string for the element name.
     */
    @Test
    public void testEndWithEmptyName() {
        NOPAction action = new NOPAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // Empty name should be accepted silently
        action.end(ctx, "");
        assertNull(action.getContext());
    }

    /**
     * Confirms that calling the methods multiple times does not change the
     * behaviour – they remain no‑ops.
     */
    @Test
    public void testRepeatedCalls() {
        NOPAction action = new NOPAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        Attributes attrs = new AttributesImpl();

        // First call
        action.begin(ctx, "first", attrs);
        action.end(ctx, "first");

        // Second call with different data
        action.begin(ctx, "second", null);
        action.end(ctx, "second");

        // Third call with nulls
        action.begin(null, null, null);
        action.end(null, null);

        // Still no exception and no internal state change
        assertNull(action.getContext());
    }
}
