package org.nrg.dicom.mizer.service.impl;

import com.google.common.base.Function;
import com.google.common.collect.Collections2;
import com.google.common.collect.Sets;
import org.nrg.dcm.edit.AttributeException;
import org.nrg.dcm.edit.ScriptApplicator;
import org.nrg.dcm.edit.ScriptEvaluationException;
import org.nrg.dcm.edit.Variable;
import org.nrg.dicom.dicomedit.dicomObject.DicomObjectI;
import org.nrg.dicom.mizer.service.AnonException;
import org.nrg.dicom.mizer.service.DEScript;
import org.nrg.dicom.mizer.service.VersionString;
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
    // TODO: Danger, the mizer is a singleton, so single stateful property will fail in web app context.
    private DEScript script;
    private static final Logger _log = LoggerFactory.getLogger(DE4Mizer.class);
    private static final List<VersionString> supportedVersions = Collections.singletonList(new VersionString("4.0"));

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
        try (final InputStream input = script.getInputStream()) {
            final ScriptApplicator applicator = new ScriptApplicator(input);
            return Sets.newHashSet(Collections2.transform(applicator.getScriptTags(), new Function<Long, Integer>() {
                @Nullable
                @Override
                public Integer apply(@Nullable final Long input) {
                    return input != null ? input.intValue() : null;
                }
            }));
        } catch (UnsupportedEncodingException e) {
            _log.info("Unsupported encoded exception, seriously?", e);
        } catch (IOException e) {
            _log.info("An error occurred reading or creating the submitted script object", e);
        } catch (ScriptEvaluationException e) {
            _log.info("There was an error in the submitted script", e);
        }
        return Collections.emptySet();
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
        try (final InputStream input = script.getInputStream()) {
            final ScriptApplicator applicator = new ScriptApplicator(input);
            final Map<String, Variable> variables = applicator.getVariables();
            return variables.keySet();
        } catch (UnsupportedEncodingException e) {
            _log.info("Unsupported encoded exception, seriously?", e);
        } catch (IOException e) {
            _log.info("An error occurred reading or creating the submitted script object", e);
        } catch (ScriptEvaluationException e) {
            _log.info("There was an error in the submitted script", e);
        }
        return Collections.emptySet();
    }
}
