package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.pattern.LiteralConverter;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class Compiler_createConverter_2_SBDTest {

    @Test
    @SuppressWarnings("unchecked")
    public void testCreateConverter() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create a Compiler and inject a simple converter map
        // -----------------------------------------------------------------
        Compiler compiler = new Compiler();

        // mock Context and its StatusManager so that addError() does not blow up
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        compiler.setContext(mockContext);

        // use reflection to set the private 'converterMap' field
        Map<String, String> converterMap = new HashMap<>();
        converterMap.put("lit", LiteralConverter.class.getName()); // a known converter
        Field mapField = Compiler.class.getDeclaredField("converterMap");
        mapField.setAccessible(true);
        mapField.set(compiler, converterMap);

        // -----------------------------------------------------------------
        // Act – successful conversion
        // -----------------------------------------------------------------
        SimpleKeywordNode knownNode = mock(SimpleKeywordNode.class);
        when(knownNode.getValue()).thenReturn("lit");

        DynamicConverter<Object> knownConverter = compiler.createConverter(knownNode);

        // -----------------------------------------------------------------
        // Assert – we obtain a LiteralConverter instance
        // -----------------------------------------------------------------
        assertNotNull("Converter should not be null for a registered keyword", knownConverter);
        assertThat(knownConverter, instanceOf(LiteralConverter.class));

        // -----------------------------------------------------------------
        // Act – unknown keyword conversion
        // -----------------------------------------------------------------
        SimpleKeywordNode unknownNode = mock(SimpleKeywordNode.class);
        when(unknownNode.getValue()).thenReturn("unknown");

        DynamicConverter<Object> unknownConverter = compiler.createConverter(unknownNode);

        // -----------------------------------------------------------------
        // Assert – null is returned and an error status is recorded
        // -----------------------------------------------------------------
        assertNull("Converter should be null for an unregistered keyword", unknownConverter);

        // capture the status that was added via addError()
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, atLeastOnce()).add(statusCaptor.capture());

        // at least one of the captured statuses must be an ErrorStatus containing the unknown keyword
        boolean errorForUnknown = statusCaptor.getAllValues().stream()
                .filter(s -> s instanceof ErrorStatus)
                .anyMatch(s -> s.getMessage().contains("unknown"));
        assertTrue("An ErrorStatus for the unknown keyword should have been added", errorForUnknown);
    }
}
