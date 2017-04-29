package org.nrg.dicom.mizer.service.impl;

import com.google.common.collect.Sets;
import org.dcm4che2.data.Tag;
import org.nrg.dicom.dicomedit.AnonException;
import org.nrg.dicom.dicomedit.DEScript;
import org.nrg.dicom.dicomedit.ScriptApplicator;
import org.nrg.dicom.dicomedit.dicomObject.DicomObjectI;
import org.nrg.dicom.mizer.service.MizerContext;
import org.nrg.dicom.mizer.service.MizerException;
import org.nrg.dicom.mizer.service.VersionString;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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

    private static final List<VersionString> supportedVersions = Collections.singletonList(new VersionString("6.0"));
    private final Logger logger = LoggerFactory.getLogger(DEScript.class);

    public DE6Mizer() {
        super(supportedVersions);
    }

    @Override
    public DicomObjectI anonymize(DicomObjectI dobj, MizerContext anonContext) throws MizerException {
        if( ! (anonContext instanceof MizerContextWithScript)) {
            throw new MizerException("DE6Mizer requires a DEScript in the anonContext.");
        }
        List<String> statements = ((MizerContextWithScript) anonContext).getScript();
        DEScript script = null;
        try {
            script = new DEScript( statements);
        } catch (AnonException e) {
            throw new MizerException(e);
        }
        try (InputStream is = script.getInputStream()) {
            DicomObjectI result = null;

            ScriptApplicator sa = new ScriptApplicator(is);

            for( String varName: sa.getExternalVariableNames()) {
                String value = (String) anonContext.getElement( varName);
                if( value == null) {
                    throw new MizerException(MessageFormat.format("Missing value for script-required variable: {0}", varName));
                }
                else {
                    sa.setVariable( varName, value);
                }
            }

            result = sa.apply(dobj);

            return result;
        } catch ( IOException e) {
            throw new MizerException(e);
        }
    }

    @Override
    public boolean understands( MizerContext context) throws MizerException {
        if( context instanceof MizerContextWithScript) {
            MizerContextWithScript sctx = (MizerContextWithScript) context;
            String scriptVersion = DEScript.parseVersionString( sctx.getScript());
            if( scriptVersion != null) {
                for( VersionString supportedVersion: supportedVersions) {
                    if( supportedVersion.matches( scriptVersion)) {
                        return true;
                    }
                }
            }
        }
        return false;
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
        Set<Integer> tags = new HashSet<>();
        if( context instanceof MizerContextWithScript) {
            MizerContextWithScript sctx = (MizerContextWithScript) context;
            DEScript script = null;
            try {
                script = new DEScript(sctx.getScript());
                tags.addAll( script.getReferencedTags());
            }
            catch( AnonException e) {
                logger.warn("Error looking for referenced tags in script: "+ script);
            }
        }
        return tags;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Set<String> getReferencedVariables(final List<MizerContext> contexts) throws MizerException {
        return new HashSet<String>() {{
            for (final MizerContext context : contexts) {
                addAll(getReferencedVariables(context));
            }
        }};
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Set<String> getReferencedVariables(final MizerContext context) throws MizerException {
        Set<String> variables = new HashSet<>();
        if( context instanceof MizerContextWithScript) {
            MizerContextWithScript sctx = (MizerContextWithScript) context;
            DEScript script = null;
            try {
                script = new DEScript(sctx.getScript());
                variables.addAll( script.getVariableNames());
            }
            catch( AnonException e) {
                logger.warn("Error looking for referenced variables in script: "+ script);
            }
        }
        return variables;
    }
}
