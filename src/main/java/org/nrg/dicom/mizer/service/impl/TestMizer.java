package org.nrg.dicom.mizer.service.impl;

import com.google.common.collect.Sets;
import org.dcm4che2.data.Tag;
import org.nrg.dicom.dicomedit.DEScript;
import org.nrg.dicom.dicomedit.dicomObject.DicomObjectI;
import org.nrg.dicom.mizer.service.MizerContext;
import org.nrg.dicom.mizer.service.MizerException;
import org.nrg.dicom.mizer.service.VersionString;

import java.util.*;

/**
 * Created by davidmaffitt on 4/7/17.
 */
//@Component
public class TestMizer extends AbstractMizer {

    private static final List<VersionString> supportedVersions = Arrays.asList( new VersionString("6.0"));

    public TestMizer() {
        super(supportedVersions);
    }

    @Override
    public DicomObjectI anonymize(DicomObjectI dobj, MizerContext anonContext) throws MizerException {
        return null;
    }

    @Override
    public boolean understands(DEScript script, Properties anonContext) throws MizerException {
        return true;
    }

    @Override
    public boolean understands( DEScript script) throws MizerException {
        return true;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Set<Integer> getScriptTags(final List<DEScript> scripts) {
        return new HashSet<Integer>() {{
            for (final DEScript script : scripts) {
                addAll(getScriptTags(script));
            }
        }};
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Set<Integer> getScriptTags(final DEScript script) {
        // TODO: Critical implementation for upload assistant.
        return Collections.singleton(Tag.PixelData - 1);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Set<String> getReferencedVariables(final List<DEScript> scripts) throws MizerException {
        return new HashSet<String>() {{
            for (final DEScript script : scripts) {
                addAll(getReferencedVariables(script));
            }
        }};
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Set<String> getReferencedVariables(final DEScript script) throws MizerException {
        // TODO: Critical implementation for upload assistant.
        return Sets.newHashSet("project", "subject", "session");
    }
}
