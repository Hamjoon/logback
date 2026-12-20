package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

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
        String originalListenerClass = System.getProperty(CoreConstants.STATUS_LISTENER_CLASS);
        String originalDebug = System.getProperty(CoreConstants.DEBUG_PROPERTY);
        try {
            System.setProperty(CoreConstants.STATUS_LISTENER_CLASS, TestListener.class.getName());
            System.setProperty(CoreConstants.DEBUG_PROPERTY, "true");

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
                System.setProperty(CoreConstants.STATUS_LISTENER_CLASS, originalListenerClass);
            } else {
                System.clearProperty(CoreConstants.STATUS_LISTENER_CLASS);
            }
            if (originalDebug != null) {
                System.setProperty(CoreConstants.DEBUG_PROPERTY, originalDebug);
            } else {
                System.clearProperty(CoreConstants.DEBUG_PROPERTY);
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
