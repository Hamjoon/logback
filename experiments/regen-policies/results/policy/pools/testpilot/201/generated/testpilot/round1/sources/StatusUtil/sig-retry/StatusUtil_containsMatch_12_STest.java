package ch.qos.logback.core.status;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import static org.junit.Assert.*;

public class StatusUtil_containsMatch_12_STest {

    @Test
    public void testContainsMatch() {
        // Arrange – create a context and add a few status entries
        ContextBase context = new ContextBase();

        // a status that should match the regex
        InfoStatus matchingStatus = new InfoStatus("Test message 123", this);
        context.getStatusManager().add(matchingStatus);

        // a status that will not match the regex (different level)
        Status nonMatchingLevel = new InfoStatus("Another message", this) {
            @Override
            public int getLevel() {
                // higher level than we will query
                return Status.ERROR;
            }
        };
        context.getStatusManager().add(nonMatchingLevel);

        // Act & Assert – positive case: regex matches and level is sufficient
        boolean contains = StatusUtil.containsMatch(
                context.getStatusManager(),
                0L,
                Status.INFO,
                "Test message \\d+");
        assertTrue("Expected to find a matching status", contains);

        // Act & Assert – negative case 1: regex does not match
        boolean notFoundByRegex = StatusUtil.containsMatch(
                context.getStatusManager(),
                0L,
                Status.INFO,
                "No such pattern");
        assertFalse("Expected not to find a status matching the wrong regex", notFoundByRegex);

        // Act & Assert – negative case 2: level too high (looking for WARN but only INFO present)
        boolean notFoundByLevel = StatusUtil.containsMatch(
                context.getStatusManager(),
                0L,
                Status.WARN,
                "Test message \\d+");
        assertFalse("Expected not to find a status when required level is higher than present", notFoundByLevel);
    }
}
