package ch.qos.logback.core.html;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.pattern.parser.Parser;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Tests the {@link HTMLLayoutBase#start()} method.
 *
 * The test verifies two behaviours in a single test method:
 * <ul>
 *   <li>When a valid conversion pattern is supplied the layout starts successfully.</li>
 *   <li>When an invalid conversion pattern is supplied the layout does not start.</li>
 * </ul>
 */
public class HTMLLayoutBase_start_5_SDTest {

    @Test
    public void testStart() {
        // -----------------------------------------------------------------
        // 1) Valid pattern – layout must start and be marked as started.
        // -----------------------------------------------------------------
        HTMLLayoutBase<DeferredProcessingAware> validLayout = new HTMLLayoutBase<DeferredProcessingAware>() {
            @Override
            public String getPresentationHeader() {
                return "";
            }

            @Override
            public String getPresentationFooter() {
                return "";
            }

            @Override
            protected Map<String, String> getDefaultConverterMap() {
                // No custom converters needed for this test.
                return Collections.emptyMap();
            }
        };
        // mock a Context – the layout only needs a non‑null context for start()
        Context mockContext = Mockito.mock(Context.class);
        validLayout.setContext(mockContext);
        validLayout.setPattern("%date %level %msg"); // a well‑formed pattern
        validLayout.start();

        assertTrue("Layout should be started with a valid pattern", validLayout.isStarted());

        // -----------------------------------------------------------------
        // 2) Invalid pattern – layout must *not* start.
        // -----------------------------------------------------------------
        HTMLLayoutBase<DeferredProcessingAware> invalidLayout = new HTMLLayoutBase<DeferredProcessingAware>() {
            @Override
            public String getPresentationHeader() {
                return "";
            }

            @Override
            public String getPresentationFooter() {
                return "";
            }

            @Override
            protected Map<String, String> getDefaultConverterMap() {
                // No custom converters needed for this test.
                return Collections.emptyMap();
            }
        };
        invalidLayout.setContext(mockContext);
        // an intentionally malformed pattern that will trigger a ScanException
        invalidLayout.setPattern("%invalid{");
        // start() should swallow the exception and leave the layout not started
        invalidLayout.start();

        assertFalse("Layout should NOT be started with an invalid pattern", invalidLayout.isStarted());

        // Additionally, ensure that the internal parser indeed threw a ScanException.
        // This is done by invoking the parser directly – it must fail for the same pattern.
        try {
            new Parser(invalidLayout.getPattern()).parse();
            fail("Parser should have thrown ScanException for the malformed pattern");
        } catch (ScanException ignored) {
            // expected – confirms that the pattern is indeed invalid
        }
    }
}
