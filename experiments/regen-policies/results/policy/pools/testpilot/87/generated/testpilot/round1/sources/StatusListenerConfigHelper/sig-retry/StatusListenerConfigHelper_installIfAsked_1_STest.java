package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.status.OnErrorConsoleStatusListener;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import static org.junit.Assert.*;

public class StatusListenerConfigHelper_installIfAsked_1_STest {

    // The debug system‑property key is not present in the version of CoreConstants used in the test harness.
    // Use the literal value that Logback expects for the debug flag.
    private static final String LOGBACK_DEBUG_KEY = "logback.debug";

    @Test
    public void testInstallIfAsked() {
        // Preserve original system properties so we can restore them after the test
        String originalDebug = System.getProperty(LOGBACK_DEBUG_KEY);
        String originalListenerClass = System.getProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY);

        try {
            // -----------------------------------------------------------------
            // 1) Verify that setting the debug flag installs OnConsoleStatusListener
            // -----------------------------------------------------------------
            // Ensure the property is not set before the test
            System.clearProperty(LOGBACK_DEBUG_KEY);
            System.clearProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY);

            Context context1 = new ContextBase();
            StatusManager sm1 = context1.getStatusManager();
            assertTrue("StatusManager should start empty", sm1.getCopyOfStatusListenerList().isEmpty());

            // Enable debug mode
            System.setProperty(LOGBACK_DEBUG_KEY, "true");

            // Call the method under test
            StatusListenerConfigHelper.installIfAsked(context1);

            // Verify that an OnConsoleStatusListener has been added
            boolean hasConsoleListener = sm1.getCopyOfStatusListenerList()
                    .stream()
                    .anyMatch(l -> l instanceof OnConsoleStatusListener);
            assertTrue("OnConsoleStatusListener should be installed when debug is true", hasConsoleListener);

            // -----------------------------------------------------------------
            // 2) Verify that a custom listener class is instantiated and added
            // -----------------------------------------------------------------
            // Reset the context to avoid interference from the previous call
            Context context2 = new ContextBase();
            StatusManager sm2 = context2.getStatusManager();
            assertTrue("StatusManager should start empty for second test", sm2.getCopyOfStatusListenerList().isEmpty());

            // Specify a custom listener class (using an existing Logback listener for simplicity)
            System.setProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY,
                    OnErrorConsoleStatusListener.class.getName());

            // Ensure debug flag is cleared so we only get the custom listener
            System.clearProperty(LOGBACK_DEBUG_KEY);

            // Call the method under test again
            StatusListenerConfigHelper.installIfAsked(context2);

            // Verify that an OnErrorConsoleStatusListener has been added
            boolean hasErrorConsoleListener = sm2.getCopyOfStatusListenerList()
                    .stream()
                    .anyMatch(l -> l instanceof OnErrorConsoleStatusListener);
            assertTrue("OnErrorConsoleStatusListener should be installed when statusListenerClass is set",
                    hasErrorConsoleListener);

        } finally {
            // Restore original system properties to avoid side‑effects for other tests
            if (originalDebug != null) {
                System.setProperty(LOGBACK_DEBUG_KEY, originalDebug);
            } else {
                System.clearProperty(LOGBACK_DEBUG_KEY);
            }
            if (originalListenerClass != null) {
                System.setProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY, originalListenerClass);
            } else {
                System.clearProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY);
            }
        }
    }
}
