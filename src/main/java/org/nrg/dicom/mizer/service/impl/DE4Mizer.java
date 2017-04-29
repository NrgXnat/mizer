package org.nrg.dicom.mizer.service.impl;

import com.google.common.base.Function;
import com.google.common.collect.Collections2;
import com.google.common.collect.Sets;
import org.nrg.dcm.edit.AttributeException;
import org.nrg.dcm.edit.ScriptApplicator;
import org.nrg.dcm.edit.ScriptEvaluationException;
import org.nrg.dcm.edit.Variable;
import org.nrg.dicom.dicomedit.AnonException;
import org.nrg.dicom.dicomedit.DEScript;
import org.nrg.dicom.dicomedit.dicomObject.DicomObjectI;
import org.nrg.dicom.mizer.service.Mizer;
import org.nrg.dicom.mizer.service.MizerContext;
import org.nrg.dicom.mizer.service.MizerException;
import org.nrg.dicom.mizer.service.VersionString;
import org.python.bouncycastle.jcajce.provider.symmetric.DES;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.annotation.Nullable;
import java.io.IOException;
import java.io.InputStream;
import java.io.UnsupportedEncodingException;
import java.text.MessageFormat;
import java.util.*;

/**
 * Handle anonymization with DicomEdit v4 scripts.
 *
 */
@Component
public class DE4Mizer extends AbstractMizer {
    private static final Logger _log = LoggerFactory.getLogger(DE4Mizer.class);
    private static final List<VersionString> supportedVersions = Collections.singletonList(new VersionString("4.0"));

    public DE4Mizer() {
        super(supportedVersions);
    }

    @Override
    public DicomObjectI anonymize(DicomObjectI dobj, MizerContext anonContext) throws MizerException {
        if( ! (anonContext instanceof MizerContextWithScript)) {
            throw new MizerException("Anonymization failed: DE4Mizer requires a script in the anonContext.");
        }
        MizerContextWithScript sctx = (MizerContextWithScript) anonContext;
        try (InputStream is = sctx.getScriptInputStream()) {
            DicomObjectI result = null;

            ScriptApplicator sa = new ScriptApplicator(is);

            Map<String, Variable> variables = sa.getVariables();

            for( String varName: variables.keySet()) {
                Variable var = variables.get( varName);
                if( var.getInitialValue() == null) {
                    String value = (String) anonContext.getElement( varName);
                    if( value == null) {
                        throw new MizerException(MessageFormat.format("Missing value for script-required variable: {0}", varName));
                    }
                    var.setValue( value);
                }
            }

            result = new org.nrg.dicom.dicomedit.dicomObject.dcm4che2.DicomObject( sa.apply( null, dobj.getDcm4che2Object()));

            return result;
        } catch ( IOException | ScriptEvaluationException | AttributeException e) {
            throw new MizerException(e);
        }
    }

    /**
     * True if scriptVersion is null, "", or matches specified version String.
     *
     * @param context {@link MizerContext} being tested
     * @return true if context is recognized.
     * @throws MizerException if shit hits the fan.
     */
    @Override
    public boolean understands( MizerContext context) throws MizerException {
        if( context instanceof MizerContextWithScript) {
            MizerContextWithScript sctx = (MizerContextWithScript) context;
            String scriptVersion = DEScript.parseVersionString( sctx.getScript());
            if( scriptVersion == null || "".equals(scriptVersion)) {
                return true;
            }
            else {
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
        if( context instanceof MizerContextWithScript) {
            MizerContextWithScript sctx = (MizerContextWithScript) context;

            try (InputStream is = sctx.getScriptInputStream()) {
                DicomObjectI result = null;

                ScriptApplicator sa = new ScriptApplicator(is);

                SortedSet<Long> variables = sa.getScriptTags();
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
        if( context instanceof MizerContextWithScript) {
            MizerContextWithScript sctx = (MizerContextWithScript) context;

            try (InputStream is = sctx.getScriptInputStream()) {
                ScriptApplicator sa = new ScriptApplicator(is);
                final Map<String, Variable> variables = sa.getVariables();
                return variables.keySet();
            } catch (IOException e) {
                _log.info("An error occurred reading or creating the submitted script object", e);
            } catch (ScriptEvaluationException e) {
                _log.info("There was an error in the submitted script", e);
            }
        }
        return Collections.emptySet();
    }
}
