package org.nrg.dicom.mizer.service;

import org.nrg.dicom.dicomedit.dicomObject.DicomObjectI;
import org.python.bouncycastle.jcajce.provider.symmetric.DES;

import java.util.Collection;
import java.util.List;
import java.util.Properties;

/**
 * Created by davidmaffitt on 4/7/17.
 */
public interface Mizer extends Comparable<Mizer> {

    DicomObjectI anonymize(DicomObjectI dobj, Properties anonContext) throws AnonException;

    boolean understands(DEScript script, Properties anonContext) throws AnonException;
    boolean understands( DEScript script) throws AnonException;

    /**
     * Versions strings are of the form max.minor.fix
     * @return
     */
    List<VersionString> getSupportedVersions();
    VersionString getMaxSupportedVersion();
}
