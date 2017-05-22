package org.nrg.dicom.mizer.service.impl;

import org.nrg.dicom.dicomedit.AnonException;
import org.nrg.dicom.dicomedit.DE6Script;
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
 */
@Component
public class DE6Mizer extends AbstractMizer {
    public DE6Mizer() {
        super(supportedVersions);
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
        final Set<Integer> tags = new HashSet<>();
        if (context instanceof MizerContextWithScript) {
            final MizerContextWithScript scriptContext = (MizerContextWithScript) context;
            try {
                final DE6Script script = new DE6Script(scriptContext.getScript());
                tags.addAll(script.getReferencedTags());
            } catch (AnonException e) {
                logger.warn("Error looking for referenced tags in script:\n" + scriptContext.getScriptAsString(), e);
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
        final Set<String> variables = new HashSet<>();
        if (context instanceof MizerContextWithScript) {
            final MizerContextWithScript scriptContext = (MizerContextWithScript) context;
            try {
                final DE6Script script = new DE6Script(scriptContext.getScript());
                variables.addAll(script.getVariableNames());
            } catch (AnonException e) {
                logger.warn("Error looking for referenced variables in script:\n" + scriptContext.getScriptAsString(), e);
            }
        }
        return variables;
    }

    @Override
    protected void anonymizeImpl(final DicomObjectI dicomObject, final MizerContextWithScript context, final long scriptId) throws MizerException {
        final List<String> statements = context.getScript();
        try {
            final DE6Script script = new DE6Script(statements);
            try (InputStream input = script.getInputStream()) {
                final ScriptApplicator applicator = new ScriptApplicator(input);

                for (final String name : applicator.getExternalVariableNames()) {
                    final String value = (String) context.getElement(name);
                    if (value == null) {
                        throw new MizerException(MessageFormat.format("Missing value for script-required variable: {0}", name));
                    } else {
                        applicator.setVariable(name, value);
                    }
                }

                applicator.apply(dicomObject);
            }
        } catch (IOException | AnonException e) {
            throw new MizerException(e);
        }
    }

    @Override
    protected String getMeaning() {
        return "XNAT DicomEdit 6 Script";
    }

    @Override
    protected String getSchemeDesignator() {
        return "XNAT";
    }

    @Override
    protected String getSchemeVersion() {
        return "1.0";
    }

    private static final List<VersionString> supportedVersions = Arrays.asList(new VersionString("6.0"), new VersionString("6.1"));
    private static final Logger              logger            = LoggerFactory.getLogger(DE6Script.class);
}
