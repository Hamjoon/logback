package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests {@link StatusListenerConfigHelper#installIfAsked(Context)}.
 * The test covers both the case where the system property is set and where it is not.
 */
public class StatusListenerConfigHelper_installIfAsked_1_SBTest {

    @Test
    public void testInstallIfAsked() {
        // Preserve original property value so we can restore it after the test
        String original = System.getProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY);

        try {
            // -----------------------------------------------------------------
            // 1) Property is set – a listener should be installed
            // -----------------------------------------------------------------
            System.setProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY,
                    OnConsoleStatusListener.class.getName());

            Context contextWithListener = new ContextBase();
            // invoke the method under test
            StatusListenerConfigHelper.installIfAsked(contextWithListener);

            // retrieve the listeners that were added to the context's StatusManager
            StatusManager smWith = contextWithListener.getStatusManager();
            // StatusManagerImpl (the default implementation) provides this accessor
            @SuppressWarnings("unchecked")
            java.util.List<StatusListener> listenersWith =
                    ((ch.qos.logback.core.status.StatusManager) smWith).getCopyOfStatusListenerList();

            // Verify that at least one listener of the expected type is present
            assertThat("Listener should have been added when property is set",
                    listenersWith, Matchers.hasItem(Matchers.instanceOf(OnConsoleStatusListener.class)));

            // -----------------------------------------------------------------
            // 2) Property is NOT set – no listener should be installed
            // -----------------------------------------------------------------
            // clear the property
            System.clearProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY);

            Context contextWithoutListener = new ContextBase();
            StatusListenerConfigHelper.installIfAsked(contextWithoutListener);

            StatusManager smWithout = contextWithoutListener.getStatusManager();
            @SuppressWarnings("unchecked")
            java.util.List<StatusListener> listenersWithout =
                    ((ch.qos.logback.core.status.StatusManager) smWithout).getCopyOfStatusListenerList();

            // The list should be empty because no property was supplied
            assertTrue("No listener should be added when property is absent", listenersWithout.isEmpty());

        } finally {
            // Restore the original system property (or clear it if it was not set)
            if (original != null) {
                System.setProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY, original);
            } else {
                System.clearProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY);
            }
        }
    }
}
