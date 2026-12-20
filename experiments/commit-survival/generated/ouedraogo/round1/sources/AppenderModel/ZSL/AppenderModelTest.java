package ch.qos.logback.core.model;

import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.processor.PhaseIndicator;
import ch.qos.logback.core.model.processor.ProcessingPhase;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class AppenderModelTest {

    /** Helper to create a fully‑populated AppenderModel for reuse */
    private AppenderModel createPopulatedModel() {
        AppenderModel m = new AppenderModel();
        m.setName("myAppender");
        m.setClassName("ch.qos.logback.core.AppenderBase");
        m.setTag("appender");
        m.setLineNumber(42);
        m.addText("some body text");
        // add a simple sub‑model (just use a plain Model instance)
        Model sub = new Model(); // Model is concrete
        sub.setName("subModel");
        m.addSubModel(sub);
        return m;
    }

    @Test
    public void testPhaseAnnotationIsSecond() {
        PhaseIndicator ann = AppenderModel.class.getAnnotation(PhaseIndicator.class);
        assertNotNull("AppenderModel must be annotated with @PhaseIndicator", ann);
        assertEquals("Phase must be SECOND", ProcessingPhase.SECOND, ann.phase());
    }

    @Test
    public void testNamePropertyInherited() {
        AppenderModel m = new AppenderModel();
        assertNull(m.getName());
        m.setName("fileAppender");
        assertEquals("fileAppender", m.getName());
    }

    @Test
    public void testClassNamePropertyInherited() {
        AppenderModel m = new AppenderModel();
        assertNull(m.getClassName());
        m.setClassName("ch.qos.logback.core.FileAppender");
        assertEquals("ch.qos.logback.core.FileAppender", m.getClassName());
    }

    @Test
    public void testTagAndLineNumber() {
        AppenderModel m = new AppenderModel();
        assertNull(m.getTag());
        assertEquals(0, m.getLineNumber());

        m.setTag("myTag");
        m.setLineNumber(100);
        assertEquals("myTag", m.getTag());
        assertEquals(100, m.getLineNumber());
    }

    @Test
    public void testBodyTextHandling() {
        AppenderModel m = new AppenderModel();
        assertTrue(m.getBodyText().isEmpty());

        m.addText("first");
        m.addText(" second");
        assertEquals("first second", m.getBodyText());
    }

    @Test
    public void testSubModelManagement() {
        AppenderModel m = new AppenderModel();
        assertTrue(m.getSubModels().isEmpty());

        Model sub1 = new Model();
        Model sub2 = new Model();
        m.addSubModel(sub1);
        m.addSubModel(sub2);

        List<Model> subs = m.getSubModels();
        assertEquals(2, subs.size());
        assertTrue(subs.contains(sub1));
        assertTrue(subs.contains(sub2));
    }

    @Test
    public void testSkipAndHandleFlags() {
        AppenderModel m = new AppenderModel();

        // defaults
        assertFalse(m.isSkipped());
        assertFalse(m.isHandled());
        assertFalse(m.isUnhandled());

        // mark as skipped
        m.markAsSkipped();
        assertTrue(m.isSkipped());

        // deep mark as skipped should also keep the flag true
        m.deepMarkAsSkipped();
        assertTrue(m.isSkipped());

        // handled flag
        m.markAsHandled();
        assertTrue(m.isHandled());
    }

    @Test
    public void testEqualsAndHashCodeConsistency() {
        AppenderModel a1 = createPopulatedModel();
        AppenderModel a2 = createPopulatedModel();

        // they have the same content, so equals should be true
        assertEquals(a1, a2);
        assertEquals(a1.hashCode(), a2.hashCode());

        // change something in a2 – they should no longer be equal
        a2.setName("differentName");
        assertNotEquals(a1, a2);
    }

    @Test
    public void testToStringContainsClassName() {
        AppenderModel m = new AppenderModel();
        String s = m.toString();
        assertNotNull(s);
        assertThat(s, containsString(AppenderModel.class.getSimpleName()));
    }

    @Test
    public void testDuplicateCreatesDeepCopy() {
        AppenderModel original = createPopulatedModel();

        Model copyRaw = Model.duplicate(original);
        assertNotSame("duplicate must return a different instance", original, copyRaw);
        assertTrue("duplicate must be an AppenderModel", copyRaw instanceof AppenderModel);
        AppenderModel copy = (AppenderModel) copyRaw;

        // all simple properties must be equal
        assertEquals(original.getName(), copy.getName());
        assertEquals(original.getClassName(), copy.getClassName());
        assertEquals(original.getTag(), copy.getTag());
        assertEquals(original.getLineNumber(), copy.getLineNumber());
        assertEquals(original.getBodyText(), copy.getBodyText());

        // sub‑models must be duplicated (different instances but equal content)
        assertEquals(original.getSubModels().size(), copy.getSubModels().size());
        for (int i = 0; i < original.getSubModels().size(); i++) {
            Model origSub = original.getSubModels().get(i);
            Model copySub = copy.getSubModels().get(i);
            assertNotSame(origSub, copySub);
            assertEquals(origSub, copySub);
        }

        // Mutating the original must not affect the copy
        original.setName("changed");
        original.addText(" more");
        original.getSubModels().clear();

        assertNotEquals(original.getName(), copy.getName());
        assertNotEquals(original.getBodyText(), copy.getBodyText());
        assertNotEquals(original.getSubModels().size(), copy.getSubModels().size());
    }

    @Test
    public void testProtectedMakeNewInstanceViaReflection() throws Exception {
        AppenderModel prototype = new AppenderModel();
        Method makeNewInstance = NamedComponentModel.class
                .getDeclaredMethod("makeNewInstance");
        makeNewInstance.setAccessible(true);
        Object newInstance = makeNewInstance.invoke(prototype);
        assertNotNull(newInstance);
        assertTrue(newInstance instanceof AppenderModel);
        assertNotSame(prototype, newInstance);
    }

    @Test
    public void testProtectedMirrorCopiesAllRelevantState() throws Exception {
        AppenderModel source = createPopulatedModel();
        AppenderModel target = new AppenderModel();

        // invoke protected mirror from ComponentModel (the nearest concrete implementation)
        Method mirror = ComponentModel.class.getDeclaredMethod("mirror", Model.class);
        mirror.setAccessible(true);
        mirror.invoke(target, source);

        // After mirroring, target should be equal to source in all public aspects
        assertEquals(source.getName(), target.getName());
        assertEquals(source.getClassName(), target.getClassName());
        assertEquals(source.getTag(), target.getTag());
        assertEquals(source.getLineNumber(), target.getLineNumber());
        assertEquals(source.getBodyText(), target.getBodyText());

        // sub‑models should be mirrored (same size and equal content)
        assertEquals(source.getSubModels().size(), target.getSubModels().size());
        for (int i = 0; i < source.getSubModels().size(); i++) {
            Model srcSub = source.getSubModels().get(i);
            Model tgtSub = target.getSubModels().get(i);
            assertEquals(srcSub, tgtSub);
        }
    }
}
