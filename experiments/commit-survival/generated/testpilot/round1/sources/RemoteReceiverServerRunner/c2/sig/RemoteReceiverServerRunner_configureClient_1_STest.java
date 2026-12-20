package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.RemoteReceiverServerRunner;
import ch.qos.logback.core.net.server.RemoteReceiverClient;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests the protected {@code configureClient(RemoteReceiverClient)} method of
 * {@link RemoteReceiverServerRunner}.  The test creates a concrete subclass that
 * exposes the protected method as {@code publicConfigureClient} and verifies
 * that the method returns {@code true} when a well‑behaved {@link RemoteReceiverClient}
 * mock is supplied.  It also checks that the client receives a call to
 * {@code setSoTimeout(int)} (the typical configuration performed by the method).
 */
public class RemoteReceiverServerRunner_configureClient_1_STest {

    /**
     * Concrete subclass that simply forwards the protected method so it can be
     * invoked from the test code.
     */
    private static class TestableRunner extends RemoteReceiverServerRunner {
        // The superclass may not have a public no‑arg constructor; if it does,
        // the default constructor is sufficient.  If a different constructor is
        // required, adjust accordingly.
        TestableRunner() {
            super();
        }

        /**
         * Exposes the protected {@code configureClient} method as public for testing.
         *
         * @param client the client to configure
         * @return the boolean result from the original protected method
         */
        public boolean publicConfigureClient(RemoteReceiverClient client) {
            return configureClient(client);
        }
    }

    @Test
    public void testConfigureClient() throws Exception {
        // Arrange: create a mock RemoteReceiverClient.  The real implementation
        // is expected to have a method {@code setSoTimeout(int)}; we stub it
        // to do nothing.
        RemoteReceiverClient client = Mockito.mock(RemoteReceiverClient.class);
        // The configureClient implementation typically calls setSoTimeout.
        // Stubbing it prevents any unexpected side‑effects.
        Mockito.doNothing().when(client).setSoTimeout(Mockito.anyInt());

        // Create the testable runner.
        TestableRunner runner = new TestableRunner();

        // Act: invoke the exposed method.
        boolean result = runner.publicConfigureClient(client);

        // Assert: the method should return true (successful configuration).
        assertTrue("configureClient should return true for a well‑behaved client", result);

        // Verify that the client was asked to set a socket timeout.
        Mockito.verify(client, Mockito.atLeastOnce()).setSoTimeout(Mockito.anyInt());
    }
}
