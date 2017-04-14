package org.nrg.dicom.mizer.service.impl;

import org.nrg.dicom.dicomedit.dicomObject.DicomObjectI;
import org.nrg.dicom.mizer.service.AnonException;
import org.nrg.dicom.mizer.service.Mizer;
import org.nrg.dicom.mizer.service.VersionString;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.MessageFormat;
import java.util.*;

/**
 * Base Mizer.
 *
 */
public abstract class AbstractMizer implements Mizer {

    protected List<VersionString> versionStrings;

    public AbstractMizer(List<VersionString> versionStrings) {
        this.versionStrings = versionStrings;
    }

    @Override
    public abstract DicomObjectI anonymize(DicomObjectI dobj, Properties anonContext) throws AnonException;

    @Override
    public abstract DicomObjectI anonymize(DicomObjectI dobj, Properties anonContext, String script) throws AnonException ;

    @Override
    public abstract boolean understands(String script, Properties anonContext) throws AnonException ;

    @Override
    public abstract boolean understands( Properties anonContext) throws AnonException ;

    @Override
    public List<VersionString> getSupportedVersions() {
        return versionStrings;
    }

    @Override
    public VersionString getMaxSupportedVersion() {
        return Collections.max( getSupportedVersions());
    }

    @Override
    public int compareTo( Mizer that) {
        return this.getMaxSupportedVersion().compareTo( that.getMaxSupportedVersion());
    }

    public void addSupportedVersion( VersionString vs) {
        versionStrings.add( vs);
    }
}
