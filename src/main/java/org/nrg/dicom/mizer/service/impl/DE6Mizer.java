package org.nrg.dicom.mizer.service.impl;

import com.google.common.collect.Sets;
import org.dcm4che2.data.Tag;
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
    // TODO: Danger, the mizer is a singleton, so single stateful property will fail in web app context.
    private DEScript script;

    private static final List<VersionString> supportedVersions = Collections.singletonList(new VersionString("6.0"));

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
     * {@inheritDoc}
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

    /**
     * {@inheritDoc}
     */
    @Override
    public Set<Integer> getScriptTags(final List<DEScript> scripts) {
        return new HashSet<Integer>() {{
            for (final DEScript script : scripts) {
                addAll(getScriptTags(script));
            }
        }};
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Set<Integer> getScriptTags(final DEScript script) {
        // TODO: Critical implementation for upload assistant.
        return Collections.singleton(Tag.PixelData - 1);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Set<String> getReferencedVariables(final List<DEScript> scripts) throws AnonException {
        return new HashSet<String>() {{
            for (final DEScript script : scripts) {
                addAll(getReferencedVariables(script));
            }
        }};
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Set<String> getReferencedVariables(final DEScript script) throws AnonException {
        // TODO: Critical implementation for upload assistant.
        return Sets.newHashSet("project", "subject", "session");
    }
}
