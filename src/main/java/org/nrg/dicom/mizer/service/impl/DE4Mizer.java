package org.nrg.dicom.mizer.service.impl;

import com.google.common.base.Function;
import com.google.common.collect.Collections2;
import com.google.common.collect.Sets;
import org.nrg.dcm.edit.AttributeException;
import org.nrg.dcm.edit.ScriptApplicator;
import org.nrg.dcm.edit.ScriptEvaluationException;
import org.nrg.dcm.edit.Variable;
import org.nrg.dicom.dicomedit.dicomObject.DicomObjectI;
import org.nrg.dicom.mizer.service.MizerContext;
import org.nrg.dicom.mizer.service.MizerException;
import org.nrg.dicom.mizer.service.VersionString;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.annotation.Nullable;
import java.io.IOException;
import java.io.InputStream;
import java.text.MessageFormat;
import java.util.*;

/**
 * Handle anonymization with DicomEdit v4 scripts.
 */
@Component
public class DE4Mizer extends AbstractMizer {
    public DE4Mizer() {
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
        if (context instanceof MizerContextWithScript) {
            final MizerContextWithScript scriptContext = (MizerContextWithScript) context;

            try (final InputStream is = scriptContext.getScriptInputStream()) {
                final ScriptApplicator sa = new ScriptApplicator(is, context.getElements());
                return Sets.newHashSet(Collections2.transform(sa.getScriptTags(), new Function<Long, Integer>() {
                    @Nullable
                    @Override
                    public Integer apply(@Nullable final Long input) {
                        return input != null ? input.intValue() : null;
                    }
                }));
            } catch (IOException e) {
                _log.info("An error occurred reading or creating the submitted script object", e);
            } catch (ScriptEvaluationException e) {
                _log.info("There was an error in the submitted script", e);
            }
        }
        return Collections.emptySet();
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
        if (context instanceof MizerContextWithScript) {
            final MizerContextWithScript scriptContext = (MizerContextWithScript) context;

            try (final InputStream input = scriptContext.getScriptInputStream()) {
                return new ScriptApplicator(input).getVariables().keySet();
            } catch (IOException e) {
                _log.info("An error occurred reading or creating the submitted script object", e);
            } catch (ScriptEvaluationException e) {
                _log.info("There was an error in the submitted script", e);
            }
        }
        return Collections.emptySet();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    protected void anonymizeImpl(final DicomObjectI dicomObject, final MizerContextWithScript context, final long scriptId) throws MizerException {
        try (final InputStream input = context.getScriptInputStream()) {
            final ScriptApplicator      applicator = new ScriptApplicator(input, context.getElements());
            final Map<String, Variable> variables  = applicator.getVariables();

            for (final String name : variables.keySet()) {
                final Variable variable = variables.get(name);
                if (variable.getInitialValue() == null) {
                    final String value = (String) context.getElement(name);
                    if (value == null) {
                        throw new MizerException(MessageFormat.format("Missing value for script-required variable: {0}", name));
                    }
                    variable.setValue(value);
                }
            }

            applicator.apply(null, dicomObject.getDcm4che2Object());
        } catch (IOException | ScriptEvaluationException | AttributeException e) {
            throw new MizerException(e);
        }
    }

    @Override
    protected String getMeaning() {
        return "XNAT DicomEdit 4 Script";
    }

    @Override
    protected String getSchemeDesignator() {
        return "XNAT";
    }

    @Override
    protected String getSchemeVersion() {
        return "1.0";
    }

    private static final Logger              _log              = LoggerFactory.getLogger(DE4Mizer.class);
    private static final List<VersionString> supportedVersions = Collections.singletonList(new VersionString("4.0"));
}
