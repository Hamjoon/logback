package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.pattern.LiteralConverter;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.status.ErrorStatus;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class Compiler_createConverter_2_STest {

    @Test
    public void testCreateConverter() {
        // Arrange – a Compiler with a real ContextBase
        ContextBase context = new ContextBase();
        Compiler compiler = new Compiler();
        compiler.setContext(context);

        // Arrange – a SimpleKeywordNode that refers to a non‑existent converter class
        SimpleKeywordNode kn = Mockito.mock(SimpleKeywordNode.class);
        Mockito.when(kn.getKeyword()).thenReturn("nonexistentConverter");
        Mockito.when(kn.getOptions()).thenReturn(new ArrayList<String>());

        // Act – invoke the package‑private createConverter method
        Converter<?> converter = compiler.createConverter(kn);

        // Assert – the returned converter should be a LiteralConverter (fallback behaviour)
        assertThat(converter, instanceOf(LiteralConverter.class));

        // Assert – an ErrorStatus should have been added to the context
        StatusManager sm = context.getStatusManager();
        List<ErrorStatus> errorStatuses = new ArrayList<>();
        for (Object statusObj : sm.getCopyOfStatusList()) {
            if (statusObj instanceof ErrorStatus) {
                errorStatuses.add((ErrorStatus) statusObj);
            }
        }
        assertThat("An ErrorStatus must be recorded", errorStatuses, hasSize(greaterThanOrEqualTo(1)));
        // The message should mention the keyword that could not be instantiated
        boolean messageMatches = errorStatuses.stream()
                .anyMatch(es -> es.getMessage().contains("nonexistentConverter"));
        assertTrue("ErrorStatus message should contain the problematic keyword", messageMatches);
    }
}
