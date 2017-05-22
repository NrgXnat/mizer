package org.nrg.dicom.mizer.service.impl;

import com.google.common.collect.Sets;
import org.dcm4che2.data.Tag;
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
    public boolean understands( MizerContext context) throws MizerException {
        return true;
    }

    @Override
    protected void anonymizeImpl(final DicomObjectI dicomObject, final MizerContextWithScript context, final long scriptId) throws MizerException {
        return;
    }

    @Override
    protected String getMeaning() {
        return "Test Mizer";
    }

    @Override
    protected String getSchemeDesignator() {
        return "Test";
    }

    @Override
    protected String getSchemeVersion() {
        return "1.0";
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Set<Integer> getScriptTags(final List<MizerContext> contexts) {
        return new HashSet<Integer>() {{
            for (final MizerContext context : contexts) {
                addAll(getScriptTags(context));
            }
        }};
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Set<Integer> getScriptTags(final MizerContext context) {
        return Collections.singleton(Tag.PixelData - 1);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Set<String> getReferencedVariables(final List<MizerContext> contexts) throws MizerException {
        return new HashSet<String>() {{
            for (final MizerContext context : contexts) {
                addAll(getReferencedVariables(context));
            }
        }};
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Set<String> getReferencedVariables(final MizerContext context) throws MizerException {
        return Sets.newHashSet("project", "subject", "session");
    }
}
