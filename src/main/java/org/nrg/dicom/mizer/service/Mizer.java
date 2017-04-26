package org.nrg.dicom.mizer.service;

import org.nrg.dicom.dicomedit.DEScript;
import org.nrg.dicom.dicomedit.dicomObject.DicomObjectI;

import java.util.List;
import java.util.Properties;
import java.util.Set;

/**
 * Created by davidmaffitt on 4/7/17.
 */
public interface Mizer extends Comparable<Mizer> {

    DicomObjectI anonymize(DicomObjectI dobj, Properties anonContext) throws MizerException;

    boolean understands(DEScript script, Properties anonContext) throws MizerException;

    boolean understands(DEScript script) throws MizerException;

    /**
     * Versions strings are of the form max.minor.fix
     *
     * @return A list of the language versions supported by this mizer implementation.
     */
    List<VersionString> getSupportedVersions();

    /**
     * Indicates the latest version supported by this mizer.
     *
     * @return The latest version supported by this mizer implementation.
     */
    VersionString getMaxSupportedVersion();

    /**
     * Returns a set containing all of the DICOM tags referenced in the list of scripts.
     *
     * @param scripts The scripts to evaluate.
     *
     * @return All of the DICOM tags referenced in the submitted scripts.
     *
     * @throws MizerException When an error occurs evaluating the submitted script.
     */
    Set<Integer> getScriptTags(final List<DEScript> scripts) throws MizerException;

    /**
     * Returns a set containing all of the DICOM tags referenced in the submitted script.
     *
     * @param script The script to evaluate.
     *
     * @return All of the DICOM tags referenced in the submitted script.
     *
     * @throws MizerException When an error occurs evaluating the submitted script.
     */
    Set<Integer> getScriptTags(final DEScript script) throws MizerException;

    /**
     * Returns a set containing all of the variables referenced in the submitted scripts.
     *
     * @param scripts The script to evaluate.
     *
     * @return All of the variables referenced in the submitted scripts.
     *
     * @throws MizerException When an error occurs evaluating the submitted scripts.
     */
    Set<String> getReferencedVariables(final List<DEScript> scripts) throws MizerException;

    /**
     * Returns a set containing all of the variables referenced in the submitted script.
     *
     * @param script The script to evaluate.
     *
     * @return All of the variables referenced in the submitted script.
     *
     * @throws MizerException When an error occurs evaluating the submitted script.
     */
    Set<String> getReferencedVariables(final DEScript script) throws MizerException;
}
