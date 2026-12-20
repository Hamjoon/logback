package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import org.junit.Assert;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;

/**
 * Fixed test for {@link ContextBase#addConfigurationEventListener(ConfigurationEventListener)}.
 *
 * The original test failed because the Logback version used in the execution
 * environment does not expose {@code ConfigurationEvent.Type} and the
 * {@code onConfigurationEvent} method may not be directly visible to the
 * compiler.  This version creates the {@code ConfigurationEvent} via reflection
 * (supporting either a nested {@code Type} or {@code Action} enum) and uses a
 * dynamic proxy to capture the callback without relying on a concrete method
 * signature.
 */
public class ContextBase_addConfigurationEventListener_29_SBTest {

    @Test
    public void testAddConfigurationEventListener() throws Exception {
        // Arrange ------------------------------------------------------------
        ContextBase context = new ContextBase();

        // Create a ConfigurationEvent instance via reflection.
        // The constructor we need has the signature (ContextBase, String, <Enum>).
        ConfigurationEvent event = createConfigurationEvent(context, "test");

        // Capture the event received by the listener using a dynamic proxy.
        final ConfigurationEvent[] received = new ConfigurationEvent[1];
        ConfigurationEventListener listener = (ConfigurationEventListener) Proxy.newProxyInstance(
                ConfigurationEventListener.class.getClassLoader(),
                new Class[]{ConfigurationEventListener.class},
                (proxy, method, args) -> {
                    // Any method that receives a ConfigurationEvent will store it.
                    if (args != null && args.length == 1 && args[0] instanceof ConfigurationEvent) {
                        received[0] = (ConfigurationEvent) args[0];
                    }
                    return null;
                });

        // Act ----------------------------------------------------------------
        context.addConfigurationEventListener(listener);
        context.fireConfigurationEvent(event);

        // Assert -------------------------------------------------------------
        Assert.assertSame("The listener should have received the exact event that was fired",
                event, received[0]);
    }

    /**
     * Creates a {@link ConfigurationEvent} instance using reflection.
     * This works with Logback versions that define the third constructor
     * argument as either {@code ConfigurationEvent.Type} or
     * {@code ConfigurationEvent.Action}.
     *
     * @param context the Logback context
     * @param origin  a string identifying the origin of the event
     * @return a new {@code ConfigurationEvent}
     * @throws Exception if reflection fails
     */
    private static ConfigurationEvent createConfigurationEvent(ContextBase context, String origin) throws Exception {
        // Find a public constructor with three parameters where the third
        // parameter is an enum (the event type).
        Constructor<?> targetCtor = null;
        for (Constructor<?> ctor : ConfigurationEvent.class.getConstructors()) {
            Class<?>[] params = ctor.getParameterTypes();
            if (params.length == 3 && Enum.class.isAssignableFrom(params[2])) {
                targetCtor = ctor;
                break;
            }
        }
        if (targetCtor == null) {
            throw new IllegalStateException("No suitable ConfigurationEvent constructor found");
        }

        // Resolve the enum class (either Type or Action) and obtain the START constant.
        Class<?> enumClass = targetCtor.getParameterTypes()[2];
        Object startEnum = Enum.valueOf((Class<Enum>) enumClass, "START");

        // Instantiate the event.
        try {
            return (ConfigurationEvent) targetCtor.newInstance(context, origin, startEnum);
        } catch (InvocationTargetException e) {
            // Unwrap the underlying exception for clearer diagnostics.
            throw e.getCause() instanceof Exception ? (Exception) e.getCause() : e;
        }
    }
}
