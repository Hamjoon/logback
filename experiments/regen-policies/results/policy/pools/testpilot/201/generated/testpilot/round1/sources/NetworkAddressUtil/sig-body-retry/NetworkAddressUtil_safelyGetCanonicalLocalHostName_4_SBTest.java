package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.MockedStatic;
import org.mockito.junit.MockitoJUnitRunner;

import java.net.SocketException;
import java.net.UnknownHostException;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Tests for {@link NetworkAddressUtil#safelyGetCanonicalLocalHostName()}.
 *
 * The original test tried to subclass {@link NetworkAddressUtil} and
 * override {@code getCanonicalLocalHostName()}, but in the current
 * Logback version that method is {@code static} and the class requires a
 * {@link Context} argument in its constructor.  This test therefore uses
 * a real {@link NetworkAddressUtil} instance together with Mockito's
 * {@code mockStatic} facility to control the behaviour of the static
 * {@code getCanonicalLocalHostName()} method.
 *
 * Two scenarios are covered:
 * <ul>
 *   <li>Successful retrieval – the static method returns a hostname and
 *       no error is recorded.</li>
 *   <li>Failure retrieval – the static method throws an {@link UnknownHostException},
 *       the wrapper logs an error and returns {@link CoreConstants#UNKNOWN_LOCALHOST}.</li>
 * </ul>
 */
@RunWith(MockitoJUnitRunner.class)
public class NetworkAddressUtil_safelyGetCanonicalLocalHostName_4_SBTest {

    /**
     * Helper that extracts the number of {@link ErrorStatus} entries recorded
     * in the {@link StatusManager} of the supplied {@link NetworkAddressUtil}.
     */
    private int getErrorCount(NetworkAddressUtil util) {
        StatusManager sm = util.getContext().getStatusManager();
        if (sm == null) {
            return 0;
        }
        List<Status> list = sm.getCopyOfStatusList();
        int count = 0;
        for (Status s : list) {
            if (s instanceof ErrorStatus) {
                count++;
            }
        }
        return count;
    }

    /**
     * Helper that returns the first error message recorded (or {@code null}
     * if none).
     */
    private String getFirstErrorMessage(NetworkAddressUtil util) {
        StatusManager sm = util.getContext().getStatusManager();
        if (sm == null) {
            return null;
        }
        for (Status s : sm.getCopyOfStatusList()) {
            if (s instanceof ErrorStatus) {
                return s.getMessage();
            }
        }
        return null;
    }

    @Test
    public void testSafelyGetCanonicalLocalHostName() throws Exception {
        // -------------------------------------------------
        // 1. Successful retrieval – the static method returns a hostname.
        // -------------------------------------------------
        Context ctxSuccess = new ContextBase();
        NetworkAddressUtil successUtil = new NetworkAddressUtil(ctxSuccess);

        try (MockedStatic<NetworkAddressUtil> mocked = mockStatic(NetworkAddressUtil.class)) {
            // mock the *static* helper method that does the real work
            mocked.when(NetworkAddressUtil::getCanonicalLocalHostName)
                  .thenReturn("my-canonical-host");

            // invoke the instance wrapper
            String successResult = successUtil.safelyGetCanonicalLocalHostName();

            assertEquals("my-canonical-host", successResult);
            assertEquals("No errors should be recorded on success", 0, getErrorCount(successUtil));
        }

        // -------------------------------------------------
        // 2. Failure retrieval – the static method throws an exception.
        // -------------------------------------------------
        Context ctxFailure = new ContextBase();
        NetworkAddressUtil failureUtil = new NetworkAddressUtil(ctxFailure);

        try (MockedStatic<NetworkAddressUtil> mocked = mockStatic(NetworkAddressUtil.class)) {
            mocked.when(NetworkAddressUtil::getCanonicalLocalHostName)
                  .thenThrow(new UnknownHostException("forced failure for test"));

            String failureResult = failureUtil.safelyGetCanonicalLocalHostName();

            assertEquals(CoreConstants.UNKNOWN_LOCALHOST, failureResult);
            assertEquals("Exactly one error should be recorded on failure", 1, getErrorCount(failureUtil));

            // Verify that the recorded error message contains the expected text.
            String errorMsg = getFirstErrorMessage(failureUtil);
            assertThat("Error message should mention the failure to obtain the canonical hostname",
                       errorMsg, containsString("Failed to get canonical local hostname"));
        }
    }
}
