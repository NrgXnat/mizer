package org.nrg.dicom.mizer.service.impl;


import org.nrg.dicom.dicomedit.DEScript;
import org.nrg.dicom.mizer.service.MizerException;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Mizer anon context for Mizers that require scripts.
 *
 * Convenience MizerContext class so users do not have to know the name of the script context element or cast it on
 * extraction.
 *
 */
public class MizerContextWithScript extends MizerContextBase {

    public MizerContextWithScript() {
    }

    public void setScript( List<String> statements) {
        setElement( "statements", statements);
    }

    public void setScript( String script) throws MizerException {
        setElement( "statements", readScript( new StringReader( script)));
    }

    public void setScript( InputStream is) throws MizerException {
        setElement( "statements", readScript( new InputStreamReader( is)));
    }

    public List<String> getScript() {
        return (List<String>) getElement("statements");
    }

    public InputStream getScriptInputStream() {
        String s = getScriptAsString();
        ByteArrayInputStream stream = null;
        try {
            stream = new ByteArrayInputStream( s.getBytes("UTF-8"));
        }
        catch( UnsupportedEncodingException ignore) {}
        return stream;
    }

    public String getScriptAsString() {
        StringBuilder sb = new StringBuilder();
        for( String s: getScript()) {
            sb.append(s).append("\n");
        }
        return sb.toString();
    }
    /**
     * Convert the list of script statements, provided by the {@link Reader}, into a List of Strings.
     * @param r {@link Reader} to script
     * @return List of Strings containing script statements.
     * @throws IOException if shit hits the fan.
     */
    protected List<String> readScript( Reader r) throws MizerException {
        try {
            BufferedReader br = new BufferedReader(r);
            List<String> lines = new ArrayList<>();
            String line;
            while ((line = br.readLine()) != null) {
                lines.add(line);
            }
            return lines;
        }
        catch( IOException e) {
            throw new MizerException(e);
        }
    }

}
