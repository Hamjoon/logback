package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ElementSelector#isContainedIn(ElementPath)}.
 */
public class ElementSelector_isContainedIn_3_SBTest {

    @Test
    public void testIsContainedIn() {
        // selector we are testing
        ElementSelector selector = new ElementSelector("appender");

        // ----- case 1: argument is null -> should return false
        assertFalse("null argument must yield false", selector.isContainedIn(null));

        // ----- case 2: ElementPath contains the selector's stable string -> true
        ElementPath pathContaining = Mockito.mock(ElementPath.class);
        Mockito.when(pathContaining.toStableString()).thenReturn("configuration/appender");
        assertTrue("path that contains selector should return true",
                selector.isContainedIn(pathContaining));

        // ----- case 3: ElementPath does NOT contain the selector's stable string -> false
        ElementPath pathNotContaining = Mockito.mock(ElementPath.class);
        Mockito.when(pathNotContaining.toStableString()).thenReturn("configuration/logger");
        assertFalse("path that does not contain selector should return false",
                selector.isContainedIn(pathNotContaining));
    }
}
