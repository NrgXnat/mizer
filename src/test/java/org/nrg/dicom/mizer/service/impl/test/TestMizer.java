/*
 * mizer: org.nrg.dicom.mizer.service.impl.test.TestMizer
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.dicom.mizer.service.impl.test;

import com.google.common.collect.Sets;
import org.dcm4che2.data.Tag;
import org.nrg.dicom.mizer.exceptions.MizerContextException;
import org.nrg.dicom.mizer.exceptions.MizerException;
import org.nrg.dicom.mizer.objects.DicomObjectI;
import org.nrg.dicom.mizer.service.MizerContext;
import org.nrg.dicom.mizer.service.VersionString;
import org.nrg.dicom.mizer.service.impl.AbstractMizer;
import org.nrg.dicom.mizer.service.impl.MizerContextWithScript;
import org.nrg.dicom.mizer.variables.BasicVariable;
import org.nrg.dicom.mizer.variables.Variable;

import java.util.*;

/**
 * Created by davidmaffitt on 4/7/17.
 */
//@Component
public class TestMizer extends AbstractMizer {

    private static final List<VersionString> supportedVersions = Collections.singletonList(new VersionString("6.0"));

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
    public Set<Variable> getReferencedVariables(final List<MizerContext> contexts) throws MizerContextException {
        return new HashSet<Variable>() {{
            for (final MizerContext context : contexts) {
                addAll(getReferencedVariables(context));
            }
        }};
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Set<Variable> getReferencedVariables(final MizerContext context) throws MizerContextException {
        final Set<Variable> variables = Sets.newHashSet();
        variables.add(new BasicVariable("project"));
        variables.add(new BasicVariable("subject"));
        variables.add(new BasicVariable("session"));
        return variables;
    }
}
