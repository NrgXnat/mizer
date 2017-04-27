package org.nrg.dicom.mizer.service.impl;

import org.nrg.dicom.dicomedit.DEScript;
import org.nrg.dicom.dicomedit.dicomObject.DicomObjectI;
import org.nrg.dicom.mizer.service.MizerContext;
import org.nrg.dicom.mizer.service.MizerException;
import org.nrg.dicom.mizer.service.Mizer;
import org.nrg.dicom.mizer.service.VersionString;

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
    public abstract DicomObjectI anonymize(DicomObjectI dobj, MizerContext anonContext) throws MizerException;

    @Override
    public abstract boolean understands(DEScript script, Properties anonContext) throws MizerException;

    @Override
    public abstract boolean understands( DEScript script) throws MizerException;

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
