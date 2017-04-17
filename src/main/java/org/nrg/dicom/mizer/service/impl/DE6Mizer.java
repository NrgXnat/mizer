package org.nrg.dicom.mizer.service.impl;

import org.nrg.dicom.dicomedit.ScriptApplicator;
import org.nrg.dicom.dicomedit.dicomObject.DicomObjectI;
import org.nrg.dicom.mizer.service.AnonException;
import org.nrg.dicom.mizer.service.DEScript;
import org.nrg.dicom.mizer.service.VersionString;
import org.springframework.stereotype.Component;

import java.io.*;
import java.text.MessageFormat;
import java.util.*;

/**
 * Handle anonymization with DicomEdit v6 scripts.
 *
 */
@Component
public class DE6Mizer extends AbstractMizer {
    private DEScript script;

    private static final List<VersionString> supportedVersions = Arrays.asList( new VersionString("6.0"));

    public DE6Mizer() {
        super(supportedVersions);
    }

    @Override
    public DicomObjectI anonymize(DicomObjectI dobj, Properties anonContext) throws AnonException {
        try (InputStream is = script.getInputStream()) {
            DicomObjectI result = null;

            ScriptApplicator sa = new ScriptApplicator(is);

            for( String varName: sa.getExternalVariableNames()) {
                String value = anonContext.getProperty( varName);
                if( value == null) {
                    throw new AnonException(MessageFormat.format("Missing value for script-required variable: {0}", varName));
                }
                else {
                    sa.setVariable( varName, value);
                }
            }

            result = sa.apply(dobj);

            return result;
        } catch ( IOException e) {
            throw new AnonException(e);
        }
    }

    /**
     * TODO ignoring anonContext.
     *
     * @param script
     * @param anonContext
     * @return
     * @throws AnonException
     */
    @Override
    public boolean understands(DEScript script, Properties anonContext) throws AnonException {
        return understands( script);
    }

    @Override
    public boolean understands( DEScript script) throws AnonException {
        String scriptVersion = script.getVersionString();
        if( scriptVersion != null) {
            for( VersionString supportedVersion: supportedVersions) {
                if( supportedVersion.matches( scriptVersion)) {
                    this.script = script;
                    return true;
                }
            }
        }
        return false;
    }

}
