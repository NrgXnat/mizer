package org.nrg.dicom.mizer.service.impl;

import org.nrg.dicom.dicomedit.dicomObject.DicomObjectI;
import org.nrg.dicom.mizer.service.AnonException;
import org.nrg.dicom.mizer.service.VersionString;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Properties;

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
    public DicomObjectI anonymize(DicomObjectI dobj, Properties anonContext) throws AnonException {
        return null;
    }

    @Override
    public DicomObjectI anonymize(DicomObjectI dobj, Properties anonContext, String script) throws AnonException {
        return null;
    }

    @Override
    public boolean understands(String script, Properties anonContext) throws AnonException {
        return true;
    }

    @Override
    public boolean understands( Properties anonContext) throws AnonException {
        return true;
    }

}
