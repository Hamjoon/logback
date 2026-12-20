package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class StatusListenerConfigHelper_installIfAsked_1_STest {

    /**
     * Verifies that {@link StatusListenerConfigHelper#installIfAsked(Context)} installs a
     * user‑specified {@link StatusListener} (via the {@code logback.statusListenerClass}
     * system property) and also installs the default console listener when the
     * {@code logback.debug} system property is set.
     */
    @Test
    public void testInstallIfAsked() {
        // -----------------------------------------------------------------
        // Arrange – mock Context and its StatusManager
        // -----------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // -----------------------------------------------------------------
        // Arrange – set system properties that trigger listener installation
        // -----------------------------------------------------------------
        // Use literal property names because the corresponding constants are not
        // available in the version of Logback used for the test.
        final String STATUS_LISTENER_CLASS_PROP = "logback.statusListenerClass";
        final String DEBUG_PROPERTY = "logback.debug";

        String originalListenerClass = System.getProperty(STATUS_LISTENER_CLASS_PROP);
        String originalDebug = System.getProperty(DEBUG_PROPERTY);
        try {
            System.setProperty(STATUS_LISTENER_CLASS_PROP, TestListener.class.getName());
            System.setProperty(DEBUG_PROPERTY, "true");

            // -----------------------------------------------------------------
            // Act – invoke the method under test
            // -----------------------------------------------------------------
            StatusListenerConfigHelper.installIfAsked(mockContext);

            // -----------------------------------------------------------------
            // Assert – the custom listener was added
            // -----------------------------------------------------------------
            ArgumentCaptor<StatusListener> listenerCaptor = ArgumentCaptor.forClass(StatusListener.class);
            Mockito.verify(mockStatusManager, Mockito.atLeastOnce()).add(listenerCaptor.capture());

            // The captured listeners must contain an instance of TestListener
            // and an instance of OnConsoleStatusListener (installed because of debug=true)
            boolean hasTestListener = listenerCaptor.getAllValues().stream()
                    .anyMatch(l -> l.getClass() == TestListener.class);
            boolean hasConsoleListener = listenerCaptor.getAllValues().stream()
                    .anyMatch(l -> l instanceof OnConsoleStatusListener);

            assertTrue("Custom TestListener should have been added", hasTestListener);
            assertTrue("OnConsoleStatusListener should have been added because logback.debug=true",
                    hasConsoleListener);
        } finally {
            // -----------------------------------------------------------------
            // Clean up – restore original system properties
            // -----------------------------------------------------------------
            if (originalListenerClass != null) {
                System.setProperty(STATUS_LISTENER_CLASS_PROP, originalListenerClass);
            } else {
                System.clearProperty(STATUS_LISTENER_CLASS_PROP);
            }
            if (originalDebug != null) {
                System.setProperty(DEBUG_PROPERTY, originalDebug);
            } else {
                System.clearProperty(DEBUG_PROPERTY);
            }
        }
    }

    /**
     * Simple {@link StatusListener} implementation used only for testing.
     * Extends {@link OnConsoleStatusListener} to avoid having to implement all
     * methods of {@link StatusListener}.
     */
    public static class TestListener extends OnConsoleStatusListener {
        // No additional behaviour required – the class exists solely so that
        // it can be instantiated via reflection by {@code installIfAsked}.
    }
}
