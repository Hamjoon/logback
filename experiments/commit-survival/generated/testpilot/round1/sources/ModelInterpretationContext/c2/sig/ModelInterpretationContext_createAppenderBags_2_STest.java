package ch.qos.logback.core.model.processor;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.spi.AppenderAttachable;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;
import org.mockito.Mockito;

/**
 * Tests for {@link ModelInterpretationContext#createAppenderBags()}.
 *
 * The method is expected to create a new {@link AppenderAttachable} instance
 * and store it in the {@link ModelInterpretationContext}'s property container
 * under the key {@link JoranConstants#APPENDER_BAG}.
 */
public class ModelInterpretationContext_createAppenderBags_2_STest {

    @Test
    public void testCreateAppenderBags() {
        // ----- Arrange -------------------------------------------------------
        // A mock Context is sufficient – the implementation does not depend on
        // any concrete behaviour for this test.
        Context mockContext = Mockito.mock(Context.class);

        // ModelInterpretationContext has a constructor that accepts a Context.
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // Before invoking the method there must be no appender bag present.
        assertNull("Appender bag should not exist before creation",
                mic.getObject(JoranConstants.APPENDER_BAG));

        // ----- Act -----------------------------------------------------------
        mic.createAppenderBags();

        // ----- Assert --------------------------------------------------------
        // The bag must now be stored in the property container.
        Object bag = mic.getObject(JoranConstants.APPENDER_BAG);
        assertNotNull("Appender bag should be created", bag);
        assertThat("Stored object must implement AppenderAttachable",
                bag, instanceOf(AppenderAttachable.class));

        // The newly created bag must be empty – asking for a non‑existent appender
        // should return null.
        AppenderAttachable<?> attachable = (AppenderAttachable<?>) bag;
        Appender<?> missing = attachable.getAppender("nonexistent");
        assertNull("Newly created appender bag must be empty", missing);
    }
}
