package org.nrg.dicom.mizer.service.impl;

import org.nrg.dicom.dicomedit.ScriptApplicator;
import org.nrg.dicom.dicomedit.dicomObject.DicomObjectI;
import org.nrg.dicom.mizer.service.AnonException;
import org.nrg.dicom.mizer.service.VersionString;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.MessageFormat;
import java.util.*;

/**
 * Handle anonymization with DicomEdit v6 scripts.
 *
 */
@Component
public class DE6Mizer extends AbstractMizer {

    private static final List<VersionString> supportedVersions = Arrays.asList( new VersionString("6.0"));

    public DE6Mizer() {
        super(supportedVersions);
    }

    @Override
    public DicomObjectI anonymize(DicomObjectI dobj, Properties anonContext) throws AnonException {
        return null;
    }

    @Override
    public DicomObjectI anonymize(DicomObjectI dobj, Properties anonContext, String script) throws AnonException {
        try (InputStream is = new ByteArrayInputStream(script.getBytes("UTF-8"))) {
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

    @Override
    public boolean understands(String script, Properties anonContext) throws AnonException {
        return true;
    }

    @Override
    public boolean understands( Properties anonContext) throws AnonException {
        return true;
    }

}
