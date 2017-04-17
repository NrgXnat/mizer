package org.nrg.dicom.mizer.service.impl;

import org.nrg.dcm.edit.AttributeException;
import org.nrg.dcm.edit.ScriptApplicator;
import org.nrg.dcm.edit.ScriptEvaluationException;
import org.nrg.dcm.edit.Variable;
import org.nrg.dicom.dicomedit.dicomObject.DicomObjectI;
import org.nrg.dicom.mizer.service.AnonException;
import org.nrg.dicom.mizer.service.DEScript;
import org.nrg.dicom.mizer.service.VersionString;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.MessageFormat;
import java.util.*;

/**
 * Handle anonymization with DicomEdit v4 scripts.
 *
 */
@Component
public class DE4Mizer extends AbstractMizer {

    private DEScript script;
    private static final List<VersionString> supportedVersions = Arrays.asList( new VersionString("4.0"));

    public DE4Mizer() {
        super(supportedVersions);
    }

    @Override
    public DicomObjectI anonymize(DicomObjectI dobj, Properties anonContext) throws AnonException {
        try (InputStream is = script.getInputStream()) {
            DicomObjectI result = null;

            ScriptApplicator sa = new ScriptApplicator(is);

            Map<String, Variable> variables = sa.getVariables();

            for( String varName: variables.keySet()) {
                Variable var = variables.get( varName);
                if( var.getInitialValue() == null) {
                    String value = anonContext.getProperty( varName);
                    if( value == null) {
                        throw new AnonException(MessageFormat.format("Missing value for script-required variable: {0}", varName));
                    }
                    var.setValue( value);
                }
            }

            result = new org.nrg.dicom.dicomedit.dicomObject.dcm4che2.DicomObject( sa.apply( null, dobj.getDcm4che2Object()));

            return result;
        } catch ( IOException | ScriptEvaluationException | AttributeException e) {
            throw new AnonException(e);
        }
    }

    // TODO ignoring anonContext
    @Override
    public boolean understands( DEScript deScript, Properties anonContext) throws AnonException {
        return understands( deScript);
    }

    @Override
    public boolean understands( DEScript script) throws AnonException {
        String scriptVersion = script.getVersionString();
        if( scriptVersion == null) {
            this.script = script;
            return true;
        }
        else {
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
