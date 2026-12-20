package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import java.util.List;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class StatusListenerConfigHelper_installIfAsked_1_SBTest {

    @Test
    public void testInstallIfAsked() {
        String key = CoreConstants.STATUS_LISTENER_CLASS_KEY;
        String original = System.getProperty(key);
        try {
            // ----- case 1: property is set, listener should be installed -----
            System.setProperty(key, OnConsoleStatusListener.class.getName());
            Context ctxWithListener = new ContextBase();
            StatusListenerConfigHelper.installIfAsked(ctxWithListener);

            StatusManager sm1 = ctxWithListener.getStatusManager();
            List<StatusListener> listeners1 = sm1.getCopyOfStatusListenerList();
            assertThat("A listener should have been added when the system property is set",
                    listeners1, hasItem(instanceOf(OnConsoleStatusListener.class)));

            // ----- case 2: property is not set, no listener should be installed -----
            System.clearProperty(key);
            Context ctxWithoutListener = new ContextBase();
            StatusListenerConfigHelper.installIfAsked(ctxWithoutListener);

            StatusManager sm2 = ctxWithoutListener.getStatusManager();
            List<StatusListener> listeners2 = sm2.getCopyOfStatusListenerList();
            assertTrue("No listeners should be added when the system property is absent", listeners2.isEmpty());

        } finally {
            // restore original system property state
            if (original != null) {
                System.setProperty(key, original);
            } else {
                System.clearProperty(key);
            }
        }
    }
}
