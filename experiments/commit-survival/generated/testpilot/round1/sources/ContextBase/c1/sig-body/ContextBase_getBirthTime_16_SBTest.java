package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.LogbackLock;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.util.ExecutorServiceUtil;
import ch.qos.logback.core.util.NetworkAddressUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ContextBase_getBirthTime_16_SBTest {

    @Test
    public void testGetBirthTime() {
        // Capture the time just before the ContextBase instance is created
        long beforeCreation = System.currentTimeMillis();

        // Create the ContextBase instance
        ContextBase context = new ContextBase();

        // Retrieve the birth time reported by the instance
        long birthTime = context.getBirthTime();

        // Capture the time immediately after creation
        long afterCreation = System.currentTimeMillis();

        // The birth time should be within the window bounded by beforeCreation and afterCreation
        assertTrue("Birth time should be between the timestamps taken before and after construction",
                birthTime >= beforeCreation && birthTime <= afterCreation);
    }
}
