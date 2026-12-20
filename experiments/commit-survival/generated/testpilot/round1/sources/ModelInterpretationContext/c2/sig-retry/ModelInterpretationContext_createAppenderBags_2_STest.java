package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.spi.AppenderAttachable;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;
import org.mockito.Mockito;

import java.lang.reflect.Method;

/**
 * Tests for {@link ModelInterpretationContext#createAppenderBags()}.
 *
 * The method is expected to create a new {@link AppenderAttachable} instance
 * and store it in the {@link ModelInterpretationContext}'s property container
 * under the key {@link JoranConstants#APPENDER_BAG}.
 *
 * The original test failed because {@code ModelInterpretationContext#getObject}
 * expects an {@code int} argument in the version of the library used for the
 * kata, while {@link JoranConstants#APPENDER_BAG} is a {@code String}.  To keep
 * the test independent of the exact signature we retrieve the object via
 * reflection, asking for a method that accepts a {@code String}.  If such a
 * method does not exist the test will fail, which is appropriate because the
 * contract of {@code createAppenderBags()} cannot be verified otherwise.
 */
public class ModelInterpretationContext_createAppenderBags_2_STest {

    /**
     * Helper that invokes {@code ModelInterpretationContext#getObject(String)}
     * via reflection.  This avoids compile‑time coupling to a particular
     * method signature.
     */
    private static Object getObjectByStringKey(ModelInterpretationContext mic, String key) {
        try {
            Method getObjectMethod = ModelInterpretationContext.class.getMethod("getObject", String.class);
            return getObjectMethod.invoke(mic, key);
        } catch (NoSuchMethodException e) {
            fail("ModelInterpretationContext does not have a getObject(String) method: " + e);
        } catch (Exception e) {
            fail("Failed to invoke getObject(String) via reflection: " + e);
        }
        return null; // unreachable
    }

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
                getObjectByStringKey(mic, JoranConstants.APPENDER_BAG));

        // ----- Act -----------------------------------------------------------
        mic.createAppenderBags();

        // ----- Assert --------------------------------------------------------
        // The bag must now be stored in the property container.
        Object bag = getObjectByStringKey(mic, JoranConstants.APPENDER_BAG);
        assertNotNull("Appender bag should be created", bag);
        assertThat("Stored object must implement AppenderAttachable",
                bag, instanceOf(AppenderAttachable.class));

        // The newly created bag must be empty – asking for a non‑existent appender
        // should return null.
        @SuppressWarnings("unchecked")
        AppenderAttachable<Appender<?>> attachable = (AppenderAttachable<Appender<?>>) bag;
        Appender<?> missing = attachable.getAppender("nonexistent");
        assertNull("Newly created appender bag must be empty", missing);
    }
}
