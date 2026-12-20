package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.joran.spi.RuleStore;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.InputStream;
import java.net.URL;
import java.net.URLConnection;

/**
 * Tests the {@code GenericXMLConfigurator#doConfigure(URL)} method.
 * The test verifies that:
 * <ul>
 *   <li>The URL connection has caching disabled.</li>
 *   <li>The input stream obtained from the connection is passed to the
 *       {@code doConfigure(InputStream, String)} overload together with the
 *       URL's external form.</li>
 *   <li>The input stream is closed in the finally block.</li>
 * </ul>
 */
public class GenericXMLConfigurator_doConfigure_2_SBTest {

    /**
     * A minimal concrete implementation of {@link GenericXMLConfigurator}
     * required for the test. The abstract methods are implemented as no‑ops.
     */
    private static class TestConfigurator extends GenericXMLConfigurator {
        @Override
        protected void addInstanceRules(RuleStore rs) {
            // no rules needed for this test
        }

        @Override
        protected void addImplicitRules(RuleStore rs) {
            // no implicit rules needed for this test
        }
    }

    @Test
    public void testDoConfigure() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Mock URL, URLConnection and InputStream
        URL mockUrl = Mockito.mock(URL.class);
        URLConnection mockConn = Mockito.mock(URLConnection.class);
        InputStream mockIn = Mockito.mock(InputStream.class);

        // Define URL behaviour
        Mockito.when(mockUrl.toExternalForm()).thenReturn("file:/test.xml");
        Mockito.when(mockUrl.openConnection()).thenReturn(mockConn);

        // Define connection behaviour
        Mockito.doNothing().when(mockConn).setUseCaches(false);
        Mockito.when(mockConn.getInputStream()).thenReturn(mockIn);

        // Create a spy of a concrete configurator so we can intercept the
        // doConfigure(InputStream, String) call without executing the real XML parsing.
        GenericXMLConfigurator configurator = Mockito.spy(new TestConfigurator());
        configurator.setContext(new ContextBase());

        // Stub the protected overload to do nothing (avoid parsing)
        Mockito.doNothing()
                .when(configurator)
                .doConfigure(Mockito.any(InputStream.class), Mockito.anyString());

        // ----- Act -----------------------------------------------------------
        configurator.doConfigure(mockUrl);

        // ----- Assert --------------------------------------------------------
        // Verify that caching was disabled on the connection
        Mockito.verify(mockConn).setUseCaches(false);

        // Verify that the overload was invoked with the exact stream and URL string
        Mockito.verify(configurator).doConfigure(mockIn, "file:/test.xml");

        // Verify that the input stream was closed in the finally block
        Mockito.verify(mockIn).close();
    }
}
