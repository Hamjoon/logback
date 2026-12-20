package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.xml.sax.InputSource;

import java.io.StringReader;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.fail;

/**
 * Fixed version of the original test.
 *
 * <p>The original test failed because:
 * <ul>
 *   <li>{@code GenericXMLConfigurator} is abstract – we need a concrete subclass.</li>
 *   <li>Several Logback SPI classes are not visible in the test class‑path, so importing them caused compilation errors.</li>
 *   <li>The test relied on Mockito to capture configuration events, but we can verify the same behaviour using the real {@code ContextBase}
 *       implementation and its {@code StatusManager}.</li>
 * </ul>
 *
 * <p>This replacement uses {@link JoranConfigurator} (a concrete subclass of {@code GenericXMLConfigurator}),
 * a real {@link ContextBase} instance and inspects the {@link StatusManager} for the expected messages.
 */
public class GenericXMLConfigurator_doConfigure_13_SBTest {

    @Test
    public void testDoConfigure() throws Exception {
        // ----- arrange -------------------------------------------------------
        // Use a real Context implementation provided by Logback
        ContextBase context = new ContextBase();

        // JoranConfigurator is a concrete subclass of GenericXMLConfigurator
        JoranConfigurator configurator = new JoranConfigurator();
        configurator.setContext(context);

        // Minimal, well‑formed XML that Logback can parse
        String xml = "<configuration></configuration>";
        InputSource inputSource = new InputSource(new StringReader(xml));

        // ----- act -----------------------------------------------------------
        try {
            configurator.doConfigure(inputSource);
        } catch (JoranException je) {
            fail("doConfigure threw an unexpected JoranException: " + je.getMessage());
        }

        // ----- assert --------------------------------------------------------
        // Grab all status messages recorded during configuration
        StatusManager statusManager = context.getStatusManager();
        List<Status> statuses = statusManager.getCopyOfStatusList();

        // 1. No warning about an empty SAX event list
        boolean hasEmptySaxWarning = statuses.stream()
                .anyMatch(s -> s.getLevel() == Status.WARN && s.getMessage().contains("Empty sax event list"));
        assertThat("No warning about an empty SAX event list should be present", hasEmptySaxWarning, is(false));

        // 2. No error about an empty model stack
        boolean hasEmptyModelError = statuses.stream()
                .anyMatch(s -> s.getLevel() == Status.ERROR && s.getMessage().contains("EMPTY_MODEL_STACK"));
        assertThat("No error about an empty model stack should be present", hasEmptyModelError, is(false));

        // 3. A successful end of configuration should be logged (INFO level)
        boolean hasSuccessInfo = statuses.stream()
                .anyMatch(s -> s.getLevel() == Status.INFO && s.getMessage().contains("End of configuration"));
        assertThat("Configuration should end successfully", hasSuccessInfo, is(true));
    }
}
